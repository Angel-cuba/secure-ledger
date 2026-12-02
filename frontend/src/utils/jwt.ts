import type { JwtPayload } from "../types/auth";

/** Reads the claims used by the local session. The server verifies the signature. */
export function decodeJwt(token: string): JwtPayload | null {
  try {
    const parts = token.split(".");
    const payload = parts[1];

    if (parts.length !== 3 || !payload) {
      return null;
    }

    // Convert the Base64URL payload to the format expected by atob.
    const base64 = payload.replace(/-/g, "+").replace(/_/g, "/");

    const padded = base64.padEnd(Math.ceil(base64.length / 4) * 4, "=");

    const bytes = Uint8Array.from(atob(padded), (char) => char.charCodeAt(0));

    const decoded = new TextDecoder().decode(bytes);
    const claims = JSON.parse(decoded);

    if (
      !claims ||
      claims.iss !== "secure-ledger" ||
      typeof claims.sub !== "string" ||
      typeof claims.username !== "string" ||
      typeof claims.iat !== "number" ||
      typeof claims.exp !== "number" ||
      !Number.isFinite(claims.iat) ||
      !Number.isFinite(claims.exp)
    ) {
      return null;
    }

    return claims as JwtPayload;
  } catch {
    return null;
  }
}

export function isTokenExpired(token: string): boolean {
  const payload = decodeJwt(token);

  if (!payload) {
    return true;
  }

  return Date.now() >= payload.exp * 1000;
}
