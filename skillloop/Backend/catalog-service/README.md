# Catalog & Search Service (SkillLoop)

Microservice des annonces de compétences : offres et demandes, catégories et recherche.
Spring Boot 3.3 / Java 21, MongoDB, Kafka (Outbox), OpenFeign + Resilience4j, sécurité OAuth2 resource server (JWT RS256 émis par le service Identity).

## Périmètre MVP (option A)

| Inclus | Reporté en « avancé » |
|---|---|
| Annonces DRAFT → PUBLISHED → ARCHIVED, masquage HIDDEN | Badge « vérifié » (toujours `false` en MVP) |
| Catégories (liste, création ADMIN) | Consommation de `DemandForecastUpdated` |
| Recherche plein texte MongoDB + filtres + tri + pagination + **facettes** | Elasticsearch et CQRS |
| Taxonomie hiérarchique (`GET /skills/tree`, `POST /skills`) | Justificatifs MinIO |
| Suggestions de saisie (`GET /search/suggestions`) | Validation par les pairs (`SkillEndorsed`) |
| Événements `SkillPublished`, `SkillUpdated` (Outbox) | |
| Consommation `UserSuspended`, `UserDeleted` (idempotente + DLT) | |

Le campus et la langue sont envoyés par le frontend à la création de l'annonce (aucun appel à Identity).

## Lancer en local

```bash
docker compose up -d mongo kafka          # MongoDB (replica set rs0) + Kafka
mvn spring-boot:run                       # port 8082
```

Swagger UI : http://localhost:8082/swagger-ui.html — les routes (hors Swagger et `/actuator/health`) exigent un JWT émis par Identity.
Tout le service dans Docker : `docker compose up --build`.

MongoDB doit être un **replica set** : les écritures annonce + outbox sont dans une même transaction.

## Variables d'environnement

| Variable | Défaut |
|---|---|
| `MONGODB_URI` | `mongodb://localhost:27017/skillloop_catalog?directConnection=true` |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:29092` |
| `JWT_JWKS_URI` | `http://localhost:8081/.well-known/jwks.json` (clés publiques d'Identity, à adapter) |
| `IDENTITY_URL` / `REPUTATION_URL` | vide (résolution par nom via Eureka) ; en local sans Eureka : `http://localhost:PORT` |
| `PUBLICATION_CHECKS_ENABLED` | `true` ; `false` pour publier sans Identity ni Reputation (développement) |
| `MIN_TRUST_SCORE` | `40` |
| `JWT_ROLES_CLAIM` | `roles` (nom du claim des rôles ; un chemin avec points est accepté, ex. `realm_access.roles`) |
| `EUREKA_URL` / `EUREKA_ENABLED` | `http://localhost:8761/eureka` / `true` |
| `CONFIG_ENABLED` / `CONFIG_SERVER_URL` | `false` / `http://localhost:8888` |

## Sécurité

- `ownerId` = claim `sub` du JWT (jamais lu dans le corps de la requête).
- Le service valide la signature des jetons avec les clés publiques d'Identity (`JWT_JWKS_URI`) et n'émet aucun jeton.
- Rôles lus dans le claim `JWT_ROLES_CLAIM` (liste ou chaîne) : `STUDENT`, `MENTOR`, `MODERATOR`, `ADMIN`, avec ou sans préfixe `ROLE_`.
- 401 : jeton absent ou invalide. 429 : limite de débit appliquée par la Gateway.

## Endpoints

| Méthode | Route | Rôles | Codes |
|---|---|---|---|
| GET | `/categories` | authentifié | 200 |
| POST | `/categories` | ADMIN | 201, 400, 403, 409 |
| POST | `/listings` | STUDENT, MENTOR, ADMIN | 201, 400, 403 |
| GET | `/listings/me?status=&page=&size=` | authentifié | 200, 400 |
| GET | `/listings/{id}` | authentifié (PUBLISHED : tous ; sinon propriétaire/ADMIN/MODERATOR) | 200, 404 |
| PUT | `/listings/{id}` | propriétaire | 200, 400, 403, 404, 409 |
| POST | `/listings/{id}/publish` | propriétaire | 200, 403, 404, 409, 422 (compte non actif ou score trop bas), 503 (Identity indisponible) |
| DELETE | `/listings/{id}` | propriétaire ou ADMIN | 204, 403, 404, 409 |
| GET | `/search/listings` | authentifié | 200, 400 |
| GET | `/search/suggestions?q=&limit=` | authentifié | 200, 400 |
| GET | `/skills/tree` | authentifié | 200 |
| POST | `/skills` | ADMIN | 201, 400, 403, 409 |

Paramètres de `GET /search/listings` : `q`, `skill`, `categoryId`, `type`, `level`, `mode`, `campus`, `language`,
`minPrice`, `maxPrice`, `verifiedOnly`, `sort` (`relevance` par défaut, `recent`, `price_asc`, `price_desc`), `page`, `size` (max 50).

La réponse contient aussi des **facettes** (`level`, `mode`, `type`, `campus`, `language`, `categoryId`) calculées sur tous les résultats du filtre, pas seulement la page affichée.

Exemple de réponse :

```json
{ "total": 37, "page": 0, "size": 20,
  "results": [{ "listingId": "…", "ownerId": "u-42", "skill": "Java", "title": "Cours de Java",
                "type": "OFFER", "level": "INTERMEDIATE", "mode": "ONLINE", "priceCredits": 2,
                "campus": "Tunis", "language": "fr", "tags": ["spring"], "score": 1.5, "verified": false }],
  "facets": { "level": { "INTERMEDIATE": 18, "BEGINNER": 9 }, "campus": { "Tunis": 21, "Sfax": 16 },
              "language": { "fr": 30, "en": 7 }, "mode": { "ONLINE": 25 }, "type": { "OFFER": 30 }, "categoryId": { "programming": 37 } } }
```

Les suggestions mélangent les noms de la taxonomie (`SKILL`) et les tags des annonces publiées (`TAG`). La taxonomie est initialisée au premier démarrage (17 compétences).

Les erreurs suivent le format RFC 7807 (`ProblemDetail`).

## Appels REST sortants (publication)

Avant de publier (`POST /listings/{id}/publish`), Catalog appelle en synchrone (OpenFeign + Resilience4j) :

| Service | Appel | Règle | Si le service est indisponible |
|---|---|---|---|
| Identity | `GET /users/{id}/public-profile` | compte existant et actif (champ `status`) | publication refusée (503) |
| Reputation | `GET /users/{id}/trust-score` | score (champ `score`) supérieur ou égal à `MIN_TRUST_SCORE` | publication acceptée, avertissement dans les logs |

Un propriétaire sans score connu (nouveau profil, 404) est accepté. Protection : délai de lecture 2 s, 3 essais au total (200 ms d'attente), circuit breaker (fenêtre de 10 appels, ouverture à 50 % d'échecs, 10 s avant nouvel essai). Le jeton de l'utilisateur est relayé aux services appelés.

**À confirmer avec les responsables d'Identity et de Reputation** : chemins, noms des champs (`status`, `score`), échelle du score, ports. Les classes à adapter sont `client/UserProfileDto`, `client/TrustScoreDto` et les deux interfaces Feign.

## Cycle de vie d'une annonce

```
DRAFT --publish--> PUBLISHED --DELETE--> ARCHIVED
  \--------------DELETE---------------/
PUBLISHED --UserSuspended / UserDeleted--> HIDDEN
```

Une annonce ARCHIVED ou HIDDEN ne peut plus être modifiée ni republiée. Il n'existe pas encore d'événement de
réactivation d'un compte : les annonces HIDDEN restent masquées.

## Événements Kafka

Enveloppe commune : `eventId, type, version, occurredAt, aggregateId, correlationId, payload`.

| Sens | Topic | Événement | Détail |
|---|---|---|---|
| Publié | `skill.events` | `SkillPublished` | à la publication |
| Publié | `skill.events` | `SkillUpdated` | modification d'une annonce PUBLISHED, ou archivage (`payload.status = ARCHIVED`) |
| Consommé | `user.events` | `UserSuspended`, `UserDeleted` | `payload.userId` → annonces PUBLISHED passent en HIDDEN |

- Clé de message = `listingId` (ordre conservé par annonce).
- Outbox : l'événement est écrit dans `outbox_events` dans la même transaction que l'annonce, puis publié par `OutboxRelay` (toutes les secondes, au moins une fois).
- Consommateur idempotent : `eventId` stocké dans `processed_events`.
- Échec de traitement : 3 tentatives puis topic `user.events.DLT`.

## Tests

```bash
mvn test
```

Tests unitaires (Mockito) : domaine, `ListingService`, `PublicationGuard`, `UserEventHandler`, `SkillTreeService`, convertisseur de rôles ; test web (`@WebMvcTest`) pour la sécurité et la validation.
À ajouter : test d'intégration de `SearchService` avec Testcontainers (MongoDB).
