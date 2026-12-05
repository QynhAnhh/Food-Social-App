import { Router } from 'express';
import { asyncHandler } from '../../common/middlewares/async-handler';
import { authenticate } from '../../common/middlewares/auth.middleware';
import { getMe, googleLogin } from './auth.controller';

export const authRouter = Router();

// Google Login API (dùng chung cho App Android và Admin Dashboard)
authRouter.post('/google', asyncHandler(googleLogin));

// Hồ sơ người dùng hiện tại (Admin Dashboard dùng để kiểm tra role = ADMIN)
authRouter.get('/me', authenticate, asyncHandler(getMe));
