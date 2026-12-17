-- V3 : alignement avec la conception du groupe (SessionEchange et ConfirmationSession)
DROP TABLE IF EXISTS rappels;
DROP TABLE IF EXISTS places_attente;
DROP TABLE IF EXISTS participants;
DROP TABLE IF EXISTS seances;
DROP TABLE IF EXISTS suivis_reservation;
DROP TABLE IF EXISTS creneaux;

CREATE TABLE sessions_echange (
                                  id                       BIGSERIAL PRIMARY KEY,
                                  demandeur_id             VARCHAR(64)   NOT NULL,
                                  mentor_id                VARCHAR(64)   NOT NULL,
                                  proposition_matching_id  VARCHAR(64),
                                  titre                    VARCHAR(150)  NOT NULL,
                                  description              VARCHAR(1000),
                                  debut                    TIMESTAMP     NOT NULL,
                                  fin                      TIMESTAMP     NOT NULL,
                                  etat                     VARCHAR(20)   NOT NULL,
                                  date_creation            TIMESTAMP     NOT NULL,
                                  CONSTRAINT chk_session_horaire CHECK (fin > debut),
                                  CONSTRAINT chk_session_utilisateurs CHECK (demandeur_id <> mentor_id),
                                  CONSTRAINT chk_session_etat CHECK (etat IN
                                                                     ('DEMANDEE','ACCEPTEE','CONFIRMEE','EN_COURS',
                                                                      'TERMINEE','ANNULEE','ABSENCE','LITIGE'))
);

CREATE TABLE confirmations_session (
                                       id                 BIGSERIAL PRIMARY KEY,
                                       session_id         BIGINT      NOT NULL REFERENCES sessions_echange(id) ON DELETE CASCADE,
                                       utilisateur_id     VARCHAR(64) NOT NULL,
                                       role               VARCHAR(20) NOT NULL,
                                       confirmee          BOOLEAN     NOT NULL DEFAULT FALSE,
                                       date_confirmation  TIMESTAMP,
                                       UNIQUE (session_id, utilisateur_id)
);

CREATE INDEX idx_sessions_demandeur ON sessions_echange(demandeur_id);
CREATE INDEX idx_sessions_mentor    ON sessions_echange(mentor_id);
CREATE INDEX idx_sessions_etat      ON sessions_echange(etat);