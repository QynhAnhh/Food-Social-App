import express from 'express';
import cors from 'cors';

import { authRouter } from './modules/auth/auth.routes';
import { usersRouter } from './modules/users/users.routes';
import { fridgeRouter } from './modules/fridge/fridge.routes';
import { recipesRouter } from './modules/recipes/recipes.routes';
import { savedFiltersRouter } from './modules/search/saved-filters.routes';
import { shoppingListRouter } from './modules/shopping-list/shopping-list.routes';
import { notificationsRouter } from './modules/notifications/notifications.routes';
import { socialRouter } from './modules/social/social.routes';
import {
  categoriesRouter,
  dietaryRegimesRouter,
  ingredientsRouter,
} from './modules/master-data/master-data.routes';
import { searchRouter } from './modules/search/search.routes';
import { errorHandler } from './common/middlewares/error.middleware';
import { globalApiLimiter } from './common/middlewares/rate-limit';
import { remoteConfigRouter } from './modules/remote-config/remote-config.routes';
import { reportsRouter } from './modules/reports/reports.routes';
import { uploadRouter } from './modules/upload/upload.routes';

export const app = express();

// Tin tưởng 1 lớp proxy (Render / Nginx) để req.ip chính xác cho rate limiting
app.set('trust proxy', 1);

// ================= MIDDLEWARE =================

const rawCorsOrigins = process.env.CORS_ORIGINS?.trim();
const allowedOrigins = rawCorsOrigins
  ? rawCorsOrigins.split(',').map((o) => o.trim()).filter(Boolean)
  : null;

app.use(
  cors({
    origin: (origin, callback) => {
      // Cho phép request không có header Origin (ứng dụng mobile, server-to-server)
      // hoặc khi chưa cấu hình CORS_ORIGINS
      if (!origin || !allowedOrigins || allowedOrigins.length === 0) {
        return callback(null, true);
      }
      if (allowedOrigins.includes(origin)) {
        return callback(null, true);
      }
      return callback(null, false);
    },
  }),
);
app.use(express.json({ limit: '1mb' }));
app.use(express.urlencoded({ extended: true, limit: '1mb' }));

// ================= HEALTH CHECK =================

app.get('/health', (_req, res) => {
  res.status(200).json({
    success: true,
    message: 'Food Social API is running',
    timestamp: new Date().toISOString(),
  });
});

// ================= API ROUTES =================

const API_PREFIX = '/api/v1';

app.use(API_PREFIX, globalApiLimiter);

app.use(`${API_PREFIX}/auth`, authRouter);
app.use(`${API_PREFIX}/users`, usersRouter);
app.use(`${API_PREFIX}/fridge`, fridgeRouter);
app.use(`${API_PREFIX}/recipes`, recipesRouter);
app.use(`${API_PREFIX}/saved-filters`, savedFiltersRouter);
app.use(`${API_PREFIX}/shopping-list`, shoppingListRouter);
app.use(`${API_PREFIX}/notifications`, notificationsRouter);
app.use(`${API_PREFIX}/social`, socialRouter);
app.use(`${API_PREFIX}/categories`, categoriesRouter);
app.use(`${API_PREFIX}/dietary-regimes`, dietaryRegimesRouter);
app.use(`${API_PREFIX}/ingredients`, ingredientsRouter);
app.use(`${API_PREFIX}/search`, searchRouter);
app.use(`${API_PREFIX}/remote-config`, remoteConfigRouter);
app.use(`${API_PREFIX}/reports`, reportsRouter);
app.use(`${API_PREFIX}/upload`, uploadRouter);

// ================= 404 HANDLER =================

app.use((_req, res) => {
  res.status(404).json({
    success: false,
    message: 'API endpoint not found',
  });
});

// ================= GLOBAL ERROR HANDLER =================

app.use(errorHandler);