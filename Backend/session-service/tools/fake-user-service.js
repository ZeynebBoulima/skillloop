const http = require("http");

http.createServer((req, res) => {
    const match = req.url.match(/^\/api\/users\/([^/]+)$/);
    res.setHeader("Content-Type", "application/json");
    if (req.method !== "GET" || !match) {
        res.statusCode = 404;
        return res.end(JSON.stringify({ message: "route inconnue" }));
    }
    const id = match[1];
    if (id.startsWith("inconnu")) {
        res.statusCode = 404;
        return res.end(JSON.stringify({ message: "utilisateur introuvable" }));
    }
    const statut = id.startsWith("suspendu") ? "SUSPENDU" : "ACTIF";
    res.end(JSON.stringify({ id, nom: "Etudiant " + id, role: "STUDENT", statut }));
}).listen(3000, () => console.log("Faux User Service sur le port 3000"));