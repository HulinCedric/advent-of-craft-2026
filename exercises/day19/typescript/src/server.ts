import { createServer, type IncomingMessage, type ServerResponse } from "node:http";
import { readFile } from "node:fs/promises";
import { extname, join } from "node:path";
import { TownArchive } from "./archive.ts";
import { systems } from "./systems.ts";

const port = Number(process.env.PORT ?? 3000);
const publicDir = join(import.meta.dirname, "..", "public");
const dev = process.argv.includes("--dev");

// In dev the archive index is built up front, so the first save doesn't keep us waiting.
const archive = new TownArchive({ indexed: dev });

const contentTypes: Record<string, string> = {
  ".html": "text/html; charset=utf-8",
  ".js": "text/javascript; charset=utf-8",
  ".css": "text/css; charset=utf-8",
};

function sendJson(res: ServerResponse, status: number, body: unknown) {
  res.writeHead(status, { "content-type": "application/json" });
  res.end(JSON.stringify(body));
}

async function readBody(req: IncomingMessage): Promise<string> {
  let body = "";
  for await (const chunk of req) body += chunk;
  return body;
}

async function serveStatic(path: string, res: ServerResponse) {
  const file = path === "/" ? "index.html" : path.slice(1);
  if (file.includes("..")) return sendJson(res, 404, { error: "not found" });
  try {
    const content = await readFile(join(publicDir, file));
    res.writeHead(200, { "content-type": contentTypes[extname(file)] ?? "application/octet-stream" });
    res.end(content);
  } catch {
    sendJson(res, 404, { error: "not found" });
  }
}

const server = createServer(async (req, res) => {
  const url = new URL(req.url ?? "/", "http://localhost");

  if (req.method === "GET" && url.pathname === "/api/systems") {
    return sendJson(res, 200, systems.map((system) => ({ ...system, notes: archive.notesOf(system.id) })));
  }

  const notes = url.pathname.match(/^\/api\/systems\/([a-z-]+)\/notes$/);
  if (notes && req.method === "PUT") {
    const systemId = notes[1];
    if (!systems.some((system) => system.id === systemId)) return sendJson(res, 404, { error: "unknown system" });
    const { text } = JSON.parse(await readBody(req));
    await archive.write(systemId, String(text));
    return sendJson(res, 200, { saved: true });
  }

  if (req.method === "GET") return serveStatic(url.pathname, res);
  sendJson(res, 404, { error: "not found" });
});

server.listen(port, () => {
  console.log(`Control Center on http://localhost:${port}${dev ? " (dev)" : ""}`);
});
