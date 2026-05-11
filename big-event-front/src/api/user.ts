import service from './axios';
import type { User, Result, LoginRequest, RegisterRequest, UpdatePasswordRequest } from '../types';

export const register = (data: RegisterRequest): Promise<Result<void>> => {
  return service.post('/user/register', data);
};

export const login = (data: LoginRequest): Promise<Result<string>> => {
  return service.post('/user/login', data);
};

export const getUserInfo = (): Promise<Result<User>> => {
  return service.get('/user/userInfo');
};

export const updateUserInfo = (data: Partial<User>): Promise<Result<void>> => {
  return service.put('/user/update', data);
};

export const updateAvatar = (avatarUrl: string): Promise<Result<void>> => {
  // 后端使用 @RequestParam 接收，所以用 params
  return service.patch('/user/updateAvatar', null, { params: { avatarUrl } });
};

export const updatePassword = (data: UpdatePasswordRequest): Promise<Result<void>> => {
  return service.post('/user/updatePwd', data);
};