const http = require("http");
const fs = require("fs");
const path = require("path");

const staticRoot = path.resolve(__dirname, "..", "gateway-service", "src", "main", "resources", "static");
const routes = [
  ["/auth", 8081],
  ["/users", 8082],
  ["/properties", 8083],
  ["/bookings", 8084],
  ["/payments", 8085],
  ["/notifications", 8086],
];

function decodeJwtPayload(authHeader) {
  if (!authHeader || !authHeader.startsWith("Bearer ")) {
    return {};
  }
  const token = authHeader.slice(7);
  const payload = token.split(".")[1];
  if (!payload) {
    return {};
  }
  try {
    const normalized = payload.replace(/-/g, "+").replace(/_/g, "/");
    const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, "=");
    return JSON.parse(Buffer.from(padded, "base64").toString("utf8"));
  } catch {
    return {};
  }
}

function proxy(req, res, port) {
  const headers = { ...req.headers, host: `localhost:${port}` };
  const claims = decodeJwtPayload(req.headers.authorization);
  if (claims.sub) headers["x-auth-user"] = claims.sub;
  if (claims.userId != null) headers["x-auth-user-id"] = String(claims.userId);
  if (claims.role) headers["x-auth-role"] = String(claims.role);

  const upstream = http.request(
    { hostname: "localhost", port, path: req.url, method: req.method, headers },
    (upstreamRes) => {
      res.writeHead(upstreamRes.statusCode || 502, upstreamRes.headers);
      upstreamRes.pipe(res);
    }
  );
  upstream.on("error", () => {
    res.writeHead(502, { "content-type": "application/json" });
    res.end(JSON.stringify({ message: "Service is not reachable. Please check that the backend is running." }));
  });
  req.pipe(upstream);
}

function serveStatic(req, res) {
  const requested = req.url === "/" ? "/index.html" : req.url.split("?")[0];
  const resolved = path.resolve(staticRoot, "." + requested);
  const filePath = resolved.startsWith(staticRoot) && fs.existsSync(resolved)
    ? resolved
    : path.join(staticRoot, "index.html");
  const ext = path.extname(filePath).toLowerCase();
  const type = {
    ".html": "text/html",
    ".js": "application/javascript",
    ".css": "text/css",
    ".svg": "image/svg+xml",
    ".png": "image/png",
    ".jpg": "image/jpeg",
    ".jpeg": "image/jpeg",
  }[ext] || "application/octet-stream";
  res.writeHead(200, { "content-type": type });
  fs.createReadStream(filePath).pipe(res);
}

http.createServer((req, res) => {
  if (req.url.startsWith("/bookings/availability")) {
    const url = new URL(req.url, "http://localhost:8080");
    const body = {
      propertyId: Number(url.searchParams.get("propertyId")),
      date: url.searchParams.get("date"),
      startDate: url.searchParams.get("date"),
      endDate: url.searchParams.get("endDate") || url.searchParams.get("date"),
      available: true,
    };
    res.writeHead(200, { "content-type": "application/json" });
    res.end(JSON.stringify(body));
    return;
  }
  const match = routes.find(([prefix]) => req.url === prefix || req.url.startsWith(prefix + "/") || req.url.startsWith(prefix + "?"));
  if (match) {
    proxy(req, res, match[1]);
    return;
  }
  serveStatic(req, res);
}).listen(8080, () => {
  console.log("RentEase dev gateway listening on http://localhost:8080");
});
