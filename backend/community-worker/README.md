# ReGlow community worker (optional Cloudflare front)

A tiny Cloudflare Worker that serves the ReGlow community catalogue from the
public [`cezii-pixel/ReGlow-Community`](https://github.com/cezii-pixel/ReGlow-Community)
repository with caching. It gives the project a `*.workers.dev` URL of its own
without any server bill.

The app does **not** need this worker to work: today it reads the catalogue
straight from `raw.githubusercontent.com`. The worker is a ready-to-deploy
front door (cache, custom path, and the place to put a future domain) —
deploy it when you want the `workers.dev` URL, then point the app at it.

## Why this instead of Neon/Supabase?

The community catalogue is static files (`index.json` + pack files). There is
no database to query, so Postgres (Neon/Supabase free tiers) would add an
account, a schema and a cold-start dependency for no benefit. Static hosting
on GitHub plus this optional Worker covers the whole protocol for free, with
no credit card (Cloudflare's free Workers plan needs no card either).

Only revisit a database if the catalogue ever needs accounts, comments or
moderation state.

## Deploy (free, no credit card)

1. Create a free Cloudflare account at <https://dash.cloudflare.com/sign-up>
   (no card required for the Workers free plan).
2. From this folder: `npm install` (installs Wrangler), then `npx wrangler login`.
3. `npm run deploy` — Wrangler prints your URL, e.g.
   `https://reglow-community.<your-account-subdomain>.workers.dev`.
4. Check: open `<your-url>/health` — expect `{"service":"reglow-community","ok":true}`,
   and `<your-url>/index.json` — expect the catalogue index from GitHub.

Free-plan limits are far above this catalogue's needs (100,000 requests/day).

## After deploying: point the app at the worker

One small app patch (not done yet, because the subdomain is only known after
deploy):

- `shared/kotlin/app/absentmotion/library/Community.kt`: base the feed URL on
  the worker URL instead of `raw.githubusercontent.com`, and update
  `CommunitySource` host/prefix checks to allow it.
- Keep the GitHub release-assets path (`CommunityReleaseSource`) as is; it
  already points at `cezii-pixel/ReGlow-Community` releases.

## Routes

- `GET /` and `GET /health` — status JSON.
- `GET /index.json` — catalogue index, proxied from GitHub raw (cached).
- `GET /<path>` — any pack file path inside the community repo (cached).

Everything else returns 404. Only `GET`/`HEAD` are accepted.
