
import { Router } from 'express';
import { asyncHandler } from '../../common/middlewares/async-handler';
import { adminLogin, googleLogin } from './auth.controller';

export const authRouter = Router();

// Google Login API
authRouter.post('/google', asyncHandler(googleLogin));

// Admin Console Login API
authRouter.post('/admin-login', asyncHandler(adminLogin));
