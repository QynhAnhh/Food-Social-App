import { Router } from 'express';
import { authenticate } from '../../common/middlewares/auth.middleware';
import { asyncHandler } from '../../common/middlewares/async-handler';
import {
  getRemoteConfig,
  updateRemoteConfigParam,
} from './remote-config.controller';

export const remoteConfigRouter = Router();

remoteConfigRouter.get('/', asyncHandler(getRemoteConfig));
remoteConfigRouter.put('/', authenticate, asyncHandler(updateRemoteConfigParam));