import service from './axios';

// 收藏文章
export const addCollection = (articleId: number): Promise<any> => {
  return service.post('/collection', null, { params: { articleId } });
};

// 取消收藏
export const removeCollection = (articleId: number): Promise<any> => {
  return service.delete('/collection', { params: { articleId } });
};

// 检查是否收藏
export const checkCollection = (articleId: number): Promise<any> => {
  return service.get('/collection/check', { params: { articleId } });
};

// 获取用户收藏列表
export const getCollections = (): Promise<any> => {
  return service.get('/collection');
};
