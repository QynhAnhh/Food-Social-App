import { Request, Response, NextFunction } from 'express';
import { ErrorCodes } from '../errors/error-codes';

export interface RateLimitOptions {
  windowMs: number;
  max: number;
  message?: string;
  skipInTest?: boolean;
}

interface WindowEntry {
  count: number;
  resetAt: number;
}

/**
 * In-memory fixed-window rate limiter keyed by req.ip.
 */
export const createRateLimiter = (options: RateLimitOptions) => {
  const {
    windowMs,
    max,
    message = 'Bạn gửi quá nhiều yêu cầu, vui lòng thử lại sau.',
    skipInTest = true,
  } = options;

  const store = new Map<string, WindowEntry>();

  const cleanup = setInterval(() => {
    const now = Date.now();
    for (const [key, entry] of store.entries()) {
      if (now >= entry.resetAt) {
        store.delete(key);
      }
    }
  }, Math.max(windowMs, 30_000));
  if (typeof cleanup.unref === 'function') {
    cleanup.unref();
  }

  return (req: Request, res: Response, next: NextFunction) => {
    if (skipInTest && process.env.NODE_ENV === 'test') {
      return next();
    }

    const key = req.ip || req.socket?.remoteAddress || 'unknown';
    const now = Date.now();
    const existing = store.get(key);

    if (!existing || now >= existing.resetAt) {
      store.set(key, { count: 1, resetAt: now + windowMs });
      return next();
    }

    existing.count += 1;
    if (existing.count > max) {
      const retryAfterSec = Math.max(1, Math.ceil((existing.resetAt - now) / 1000));
      res.setHeader('Retry-After', String(retryAfterSec));
      return res.status(429).json({
        success: false,
        errorCode: ErrorCodes.RATE_LIMITED,
        message,
      });
    }

    return next();
  };
};

export const globalApiLimiter = createRateLimiter({
  windowMs: 60 * 1000,
  max: 300,
  message: 'Quá nhiều yêu cầu tới hệ thống, vui lòng thử lại sau 1 phút.',
});

export const strictWriteLimiter = createRateLimiter({
  windowMs: 60 * 1000,
  max: 20,
  message: 'Bạn thao tác quá nhanh, vui lòng thử lại sau ít phút.',
});
