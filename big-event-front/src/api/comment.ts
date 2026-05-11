import service from './axios';
import type { Comment } from '../types';

// 新增评论
export const addComment = (data: Comment): Promise<any> => {
  return service.post('/comment', data);
};

// 根据文章ID查询评论列表
export const getCommentsByArticleId = (articleId: number): Promise<any> => {
  return service.get(`/comment/article/${articleId}`);
};

// 根据用户ID查询评论列表
export const getCommentsByUserId = (): Promise<any> => {
  return service.get('/comment/user');
};

// 删除评论
export const deleteComment = (id: number): Promise<any> => {
  return service.delete(`/comment/${id}`);
};
