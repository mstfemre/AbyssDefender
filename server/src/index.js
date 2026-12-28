const modes = ['classic', 'endless'];
const bodyLimit = 1024;

function json(data, status = 200, headers = {}) {
  return Response.json(data, { status, headers: { 'Cache-Control': 'no-store', ...headers } });
}

function error(message, status, headers) {
  return json({ error: message }, status, headers);
}

async function readScore(request) {
  if (Number(request.headers.get('Content-Length')) > bodyLimit) {
    return error('Request body is too large.', 413);
  }

  const reader = request.body?.getReader();
  if (!reader) return error('Send a JSON object.', 400);

  const bytes = new Uint8Array(bodyLimit);
  let size = 0;
  let data;
  try {
    for (;;) {
      const { done, value } = await reader.read();
      if (done) break;
      if (size + value.byteLength > bodyLimit) {
        await reader.cancel();
        return error('Request body is too large.', 413);
      }
      bytes.set(value, size);
      size += value.byteLength;
    }
    data = JSON.parse(new TextDecoder('utf-8', { fatal: true }).decode(bytes.subarray(0, size)));
  } catch {
    return error('Send a JSON object.', 400);
  } finally {
    reader.releaseLock();
  }

  if (!data || typeof data !== 'object' || Array.isArray(data)) {
    return error('Send a JSON object.', 400);
  }

  const { mode, players, score } = data;
  const name = typeof data.name === 'string' ? data.name.trim().replace(/\s+/g, ' ').normalize('NFC') : '';
  if (!/^[\p{L}\p{Nd} _-]{2,12}$/u.test(name)) return error('Use 2–12 letters, digits, spaces, underscores or hyphens.', 400);
  if (!modes.includes(mode)) return error('Choose Classic or Endless.', 400);
  if (players !== 1 && players !== 2) return error('Choose 1 or 2 players.', 400);
  if (!Number.isInteger(score) || score < 1 || score > 2000000) {
    return error('Score must be a whole number from 1 to 2000000.', 400);
  }

  return { name, mode, players, score };
}

async function scoresApi(request, env, url) {
  if (url.pathname !== '/api/scores') return error('API path not found.', 404);

  if (request.method === 'GET') {
    try {
      const [classic, endless] = await env.DB.batch(modes.map(mode => env.DB.prepare(`
        SELECT name, players, score, created_at AS date
        FROM scores WHERE mode = ?
        ORDER BY score DESC, created_at ASC LIMIT 10
      `).bind(mode)));
      return json({ classic: classic.results, endless: endless.results });
    } catch {
      return error('Leaderboard is unavailable.', 503);
    }
  }

  if (request.method !== 'POST') return error('Method not allowed.', 405, { Allow: 'GET, POST' });
  if (request.headers.get('Origin') !== url.origin) return error('Origin is not allowed.', 403);

  const entry = await readScore(request);
  if (entry instanceof Response) return entry;

  const { name, mode, players, score } = entry;
  try {
    const { success } = await env.SCORE_LIMIT.limit({ key: request.headers.get('CF-Connecting-IP') || 'unknown' });
    if (!success) return error('Too many scores. Try again in a minute.', 429);

    const [, standing] = await env.DB.batch([
      env.DB.prepare(`
        INSERT INTO scores (mode, name, players, score, created_at)
        VALUES (?, ?, ?, ?, ?)
        ON CONFLICT (mode, players, name) DO UPDATE SET
          name = excluded.name, score = excluded.score, created_at = excluded.created_at
        WHERE excluded.score > scores.score
      `).bind(mode, name, players, score, new Date().toISOString()),
      env.DB.prepare(`
        SELECT score AS best,
          1 + (SELECT COUNT(*) FROM scores AS higher
               WHERE higher.mode = best.mode AND higher.score > best.score) AS rank
        FROM scores AS best WHERE mode = ? AND players = ? AND name = ?
      `).bind(mode, players, name),
    ]);
    const { rank, best } = standing.results[0];
    return json({ ok: true, rank, best });
  } catch {
    return error('Leaderboard is unavailable.', 503);
  }
}

// CheerpJ reads the jar in byte ranges, which static assets do not answer
// by themselves, so single ranges are cut here.
export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (url.pathname === '/api' || url.pathname.startsWith('/api/')) {
      return scoresApi(request, env, url);
    }
    if (request.method !== 'GET' && request.method !== 'HEAD') {
      return new Response('Method not allowed', { status: 405 });
    }
    const range = /^bytes=(\d*)-(\d*)$/.exec(request.headers.get('Range') ?? '');
    const headers = new Headers(request.headers);
    headers.delete('Range');
    if (range) {
      headers.delete('If-None-Match');
      headers.delete('If-Modified-Since');
    }
    const asset = await env.ASSETS.fetch(new Request(request.url, { method: range ? 'GET' : request.method, headers }));
    const out = new Response(asset.body, asset);
    out.headers.set('Accept-Ranges', 'bytes');
    if (!range || asset.status !== 200 || (!range[1] && !range[2])) return out;

    const file = await out.arrayBuffer();
    const size = file.byteLength;
    const start = range[1] ? Number(range[1]) : Math.max(0, size - Number(range[2]));
    const end = range[1] && range[2] ? Math.min(Number(range[2]), size - 1) : size - 1;
    if (start > end) {
      return new Response(null, { status: 416, headers: { 'Content-Range': `bytes */${size}` } });
    }
    const part = new Headers(out.headers);
    part.set('Content-Range', `bytes ${start}-${end}/${size}`);
    part.set('Content-Length', String(end - start + 1));
    // The size and range must describe the file itself, not a compressed copy.
    part.set('Cache-Control', 'public, max-age=0, must-revalidate, no-transform');
    return new Response(request.method === 'HEAD' ? null : file.slice(start, end + 1), { status: 206, headers: part });
  },
};
