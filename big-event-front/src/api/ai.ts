import service from './axios';
import type { Result } from '../types';

export const aiChat = (message: string): Promise<Result<string>> => {
  return service.post('/ai/chat', { message });
};
