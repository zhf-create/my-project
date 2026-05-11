import service from './axios';

// 点赞文章
export const addLike = (articleId: number): Promise<any> => {
  return service.post('/like', null, { params: { articleId } });
};

// 取消点赞
export const removeLike = (articleId: number): Promise<any> => {
  return service.delete('/like', { params: { articleId } });
};

// 检查是否点赞
export const checkLike = (articleId: number): Promise<any> => {
  return service.get('/like/check', { params: { articleId } });
};

// 获取文章点赞数
export const getLikeCount = (articleId: number): Promise<any> => {
  return service.get('/like/count', { params: { articleId } });
};
