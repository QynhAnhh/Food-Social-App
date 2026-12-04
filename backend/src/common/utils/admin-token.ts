import crypto from 'crypto';

const ADMIN_TOKEN_PREFIX = 'admin.';
const ADMIN_SESSION_TTL_MS = 24 * 60 * 60 * 1000; // 24 hours

export interface AdminTokenPayload {
  userId: string;
  email: string;
  role: 'ADMIN';
  iat: number;
  exp: number;
}

function getSecret(): string {
  return process.env.ADMIN_JWT_SECRET || process.env.DATABASE_URL || 'food-social-admin-dev-secret';
}

export function signAdminToken(
  input: { userId: string; email: string; role: 'ADMIN' },
  ttlMs: number = ADMIN_SESSION_TTL_MS,
): { token: string; expiresAt: number } {
  const now = Date.now();
  const payload: AdminTokenPayload = {
    userId: input.userId,
    email: input.email,
    role: input.role,
    iat: now,
    exp: now + ttlMs,
  };

  const encodedPayload = Buffer.from(JSON.stringify(payload), 'utf8').toString('base64url');
  const signature = crypto
    .createHmac('sha256', getSecret())
    .update(encodedPayload)
    .digest('base64url');

  return {
    token: `${ADMIN_TOKEN_PREFIX}${encodedPayload}.${signature}`,
    expiresAt: payload.exp,
  };
}

export function verifyAdminToken(token: string): AdminTokenPayload | null {
  if (!token.startsWith(ADMIN_TOKEN_PREFIX)) {
    return null;
  }

  const raw = token.slice(ADMIN_TOKEN_PREFIX.length);
  const parts = raw.split('.');
  if (parts.length !== 2) {
    return null;
  }

  const [encodedPayload, receivedSig] = parts;
  const expectedSig = crypto
    .createHmac('sha256', getSecret())
    .update(encodedPayload)
    .digest('base64url');

  const receivedBuf = Buffer.from(receivedSig, 'utf8');
  const expectedBuf = Buffer.from(expectedSig, 'utf8');
  if (receivedBuf.length !== expectedBuf.length || !crypto.timingSafeEqual(receivedBuf, expectedBuf)) {
    return null;
  }

  try {
    const parsed = JSON.parse(
      Buffer.from(encodedPayload, 'base64url').toString('utf8'),
    ) as Partial<AdminTokenPayload>;

    if (
      !parsed ||
      typeof parsed.userId !== 'string' ||
      typeof parsed.email !== 'string' ||
      parsed.role !== 'ADMIN' ||
      typeof parsed.exp !== 'number' ||
      Date.now() >= parsed.exp
    ) {
      return null;
    }

    return parsed as AdminTokenPayload;
  } catch {
    return null;
  }
}
