import { Router } from 'express';
import { authenticate, requireAdmin } from '../../common/middlewares/auth.middleware';
import { asyncHandler } from '../../common/middlewares/async-handler';
import {
  reportRecipe,
  reportComment,
  getAdminReports,
  resolveAdminReport,
} from './reports.controller';

export const reportsRouter = Router();

// Toàn bộ các route báo cáo đều yêu cầu xác thực người dùng
reportsRouter.use(authenticate);

// ================= USER REPORT ROUTES =================
reportsRouter.post('/recipes/:recipeId', asyncHandler(reportRecipe));
reportsRouter.post('/comments/:commentId', asyncHandler(reportComment));

// ================= ADMIN REPORT MANAGEMENT ROUTES =================
reportsRouter.get('/admin', requireAdmin, asyncHandler(getAdminReports));
reportsRouter.patch('/admin/:reportId/resolve', requireAdmin, asyncHandler(resolveAdminReport));
