import service from './axios';
import type { Category, Result } from '../types';

export const addCategory = (data: Category): Promise<Result<void>> => {
  return service.post('/category/add', data);
};

export const getCategoryList = (): Promise<Result<Category[]>> => {
  return service.get('/category');
};

export const getCategoryDetail = (id: number): Promise<Result<Category>> => {
  return service.get('/category/detail', { params: { id } });
};

export const updateCategory = (data: Category): Promise<Result<void>> => {
  return service.put('/category', data);
};

export const deleteCategory = (id: number): Promise<Result<void>> => {
  return service.delete(`/category/${id}`);
};