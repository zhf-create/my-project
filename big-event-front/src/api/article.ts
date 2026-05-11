import service from './axios';
import type { Article, Result, PageBean } from '../types';

export const addArticle = (data: Article): Promise<Result<void>> => {
  return service.post('/article', data);
};

export const getArticleList = (params: {
  pageNum: number;
  pageSize: number;
  categoryId?: number;
  state?: string;
}): Promise<Result<PageBean<Article>>> => {
  return service.get('/article', { params });
};

export const getArticleDetail = (id: number): Promise<Result<Article>> => {
  return service.get(`/article/${id}`);
};

export const updateArticle = (id: number, data: Article): Promise<Result<void>> => {
  return service.put(`/article/${id}`, data);
};

export const deleteArticle = (id: number): Promise<Result<void>> => {
  return service.delete(`/article/${id}`);
};

export const searchArticle = (params: {
  pageNum: number;
  pageSize: number;
  keyword: string;
}): Promise<Result<PageBean<Article>>> => {
  return service.get('/article/search', { params });
};

export const searchArticleByTitle = (title: string): Promise<Result<Article>> => {
  return service.get('/article/search/title', { params: { title } });
};

// 获取用户文章列表
export const getUserArticles = (pageNum: number, pageSize: number): Promise<Result<PageBean<Article>>> => {
  return service.get('/article/user', { params: { pageNum, pageSize } });
};