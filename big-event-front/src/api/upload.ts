import service from './axios';
import type { Result } from '../types';

export const uploadFile = (file: File): Promise<Result<string>> => {
  const formData = new FormData();
  formData.append('file', file);
  return service.post('/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
};