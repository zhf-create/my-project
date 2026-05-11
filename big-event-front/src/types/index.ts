export interface User {
  id: number;
  username: string;
  nickname: string;
  email: string;
  userPic: string;
  createTime: string;
  updateTime: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
}
// 更新密码请求
export interface UpdatePasswordRequest {
  oldPwd: string;
  newPwd: string;
  rePwd: string;
}

// 评论
export interface Comment {
  id?: number;
  content: string;
  articleId: number;
  userId?: number;
  parentId?: number;
  createTime?: string;
  updateTime?: string;
}

export interface Category {
  id: number;
  categoryName: string;
  categoryAlias: string;
  createUser: number;
  createTime: string;
  updateTime: string;
}

export interface Article {
  id: number;
  title: string;
  content: string;
  coverImg: string;
  state: '已发布' | '草稿';
  categoryId: number | null;
  createUser: number;
  createTime: string;
  updateTime: string;
}

export interface PageBean<T> {
  total: number;
  items: T[];
}

export interface Result<T = any> {
  code: number;
  message: string;
  data: T;
}