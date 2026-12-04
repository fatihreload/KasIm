async function hashDeviceId(id, secret) {
  const key = await crypto.subtle.importKey(
    "raw",
    new TextEncoder().encode(secret),
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["sign"]
  );

  const signature = await crypto.subtle.sign(
    "HMAC",
    key,
    new TextEncoder().encode(id)
  );

  return Array.from(new Uint8Array(signature))
    .map(b => b.toString(16).padStart(2, "0"))
    .join("");
}

function json(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "Content-Type": "application/json",
      "Cache-Control": "no-store",
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type"
    }
  });
}

const TRIAL_DURATION_SECONDS = 3 * 24 * 60 * 60; // 259200 detik = 3 hari

export default {
  async fetch(request, env) {
    try {
      const url = new URL(request.url);

      if (request.method === "OPTIONS") {
        return json({ success: true });
      }

      if (request.method === "GET" && url.pathname === "/") {
        return json({
          app: "KasIm License API",
          status: "online"
        });
      }

      if (request.method !== "POST") {
        return json({ error: "Method not allowed" }, 405);
      }

      if (
        url.pathname !== "/trial/start" &&
        url.pathname !== "/trial/status"
      ) {
        return json({ error: "Endpoint not found" }, 404);
      }

      if (!env.DB || !env.DEVICE_HASH_SECRET) {
        return json({ error: "Server configuration incomplete" }, 500);
      }

      let body;

      try {
        body = await request.json();
      } catch {
        return json({ error: "Invalid JSON" }, 400);
      }

      const deviceId =
        typeof body.deviceId === "string"
          ? body.deviceId.trim()
          : "";

      if (deviceId.length < 8 || deviceId.length > 128) {
        return json({ error: "Invalid device ID" }, 400);
      }

      const deviceHash = await hashDeviceId(
        deviceId,
        env.DEVICE_HASH_SECRET
      );

      const now = Math.floor(Date.now() / 1000);

      if (url.pathname === "/trial/start") {
        const inserted = await env.DB.prepare(`
          INSERT OR IGNORE INTO trial_devices
          (device_hash, started_at, expires_at, last_seen, status)
          VALUES (?, ?, ?, ?, 'TRIAL')
        `).bind(
          deviceHash,
          now,
          now + TRIAL_DURATION_SECONDS,
          now
        ).run();

        const row = await env.DB.prepare(`
          SELECT started_at, expires_at, status
          FROM trial_devices
          WHERE device_hash = ?
        `).bind(deviceHash).first();

        if (!row) {
          return json({ error: "Database error" }, 500);
        }

        const active =
          row.status === "TRIAL" && row.expires_at > now;

        if (!active) {
          await env.DB.prepare(`
            UPDATE trial_devices
            SET status = 'EXPIRED', last_seen = ?
            WHERE device_hash = ?
          `).bind(now, deviceHash).run();
        }

        return json({
          success: true,
          newTrial: inserted.meta.changes === 1,
          allowed: active,
          status: active ? "TRIAL" : "EXPIRED",
          remainingSeconds: Math.max(0, row.expires_at - now)
        });
      }

      const row = await env.DB.prepare(`
        SELECT started_at, expires_at, status
        FROM trial_devices
        WHERE device_hash = ?
      `).bind(deviceHash).first();

      if (!row) {
        return json({
          success: true,
          allowed: false,
          status: "NOT_STARTED",
          remainingSeconds: 0
        });
      }

      const active =
        row.status === "TRIAL" && row.expires_at > now;

      await env.DB.prepare(`
        UPDATE trial_devices
        SET last_seen = ?, status = ?
        WHERE device_hash = ?
      `).bind(
        now,
        active ? "TRIAL" : "EXPIRED",
        deviceHash
      ).run();

      return json({
        success: true,
        allowed: active,
        status: active ? "TRIAL" : "EXPIRED",
        remainingSeconds: Math.max(0, row.expires_at - now)
      });

    } catch (error) {
      console.error("KasIm API error:", error);
      return json({ error: "Internal server error" }, 500);
    }
  }
};
