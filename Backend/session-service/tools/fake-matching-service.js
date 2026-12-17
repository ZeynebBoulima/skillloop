const http = require("http");

http.createServer((req, res) => {
    const match = req.url.match(/^\/api\/propositions\/([^/]+)$/);
    res.setHeader("Content-Type", "application/json");
    if (req.method !== "GET" || !match) {
        res.statusCode = 404;
        return res.end(JSON.stringify({ message: "route inconnue" }));
    }
    const id = match[1];
    if (id.startsWith("inconnue")) {
        res.statusCode = 404;
        return res.end(JSON.stringify({ message: "proposition introuvable" }));
    }
    const statut = id.startsWith("attente") ? "EN_ATTENTE" : "ACCEPTEE";
    res.end(JSON.stringify({
        id, demandeurId: "u1", mentorId: "u2",
        competence: "React", score: 0.87, statut
    }));
}).listen(8083, () => console.log("Faux Matching sur le port 8083"));