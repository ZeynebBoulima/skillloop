const crypto = require("crypto");

const [, , sub, role = "STUDENT"] = process.argv;
if (!sub) {
    console.log("Usage : node tools\\generer-jeton.js <idUtilisateur> [role]");
    process.exit(1);
}
const secret = process.env.JWT_SECRET || "cle-secrete-de-test-skillloop-0123456789-abcdef";
const b64 = (o) => Buffer.from(JSON.stringify(o)).toString("base64url");
const maintenant = Math.floor(Date.now() / 1000);

const entete = b64({ alg: "HS256", typ: "JWT" });
const charge = b64({ sub, role, iat: maintenant, exp: maintenant + 3600 });
const signature = crypto.createHmac("sha256", secret).update(entete + "." + charge).digest("base64url");

console.log(entete + "." + charge + "." + signature);