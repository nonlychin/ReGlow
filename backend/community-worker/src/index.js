const SAFE_PATH = /^[A-Za-z0-9._/-]+$/;

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method !== "GET" && request.method !== "HEAD") {
      return json({ error: "method not allowed" }, 405);
    }
    if (url.pathname === "/" || url.pathname === "/health") {
      return json({ service: "reglow-community", ok: true });
    }
    const name = url.pathname.replace(/^\/+/, "");
    if (!name || !SAFE_PATH.test(name) || name.split("/").some((part) => part === "." || part === "..")) {
      return json({ error: "not found" }, 404);
    }
    const target = env.UPSTREAM_RAW.replace(/\/?$/, "/") + name;
    const upstream = await fetch(target, { method: request.method, cf: { cacheTtl: 300, cacheEverything: true } });
    if (!upstream.ok) {
      return json({ error: "upstream not found" }, upstream.status === 404 ? 404 : 502);
    }
    const headers = new Headers(upstream.headers);
    headers.set("Cache-Control", "public, max-age=300, s-maxage=3600");
    headers.set("Access-Control-Allow-Origin", "*");
    return new Response(upstream.body, { status: upstream.status, headers });
  }
};

function json(value, status) {
  return new Response(JSON.stringify(value), {
    status: status || 200,
    headers: { "Content-Type": "application/json", "Access-Control-Allow-Origin": "*" }
  });
}
