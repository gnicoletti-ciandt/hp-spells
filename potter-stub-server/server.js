const http = require("http");
const spells = require("./spells.json");

const PORT = process.env.PORT ? Number(process.env.PORT) : 4200;

function sendJson(res, status, body) {
  res.writeHead(status, {
    "Content-Type": "application/json",
    "Access-Control-Allow-Origin": "*",
  });
  res.end(JSON.stringify(body));
}

const server = http.createServer((req, res) => {
  const url = new URL(req.url, `http://${req.headers.host}`);

  if (req.method !== "GET" || url.pathname !== "/en/spells") {
    sendJson(res, 404, { error: "not found" });
    return;
  }

  const search = url.searchParams.get("search");
  if (search === null) {
    sendJson(res, 200, spells);
    return;
  }

  const normalizedSearch = search.trim().toLowerCase();
  if (!normalizedSearch) {
    sendJson(res, 200, []);
    return;
  }

  const matches = spells.filter(({ spell }) =>
    spell.toLowerCase().includes(normalizedSearch)
  );
  sendJson(res, 200, matches);
});

server.listen(PORT, () => {
  console.log(`potter-stub-server listening on http://localhost:${PORT}`);
});
