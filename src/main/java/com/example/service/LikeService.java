package com.example.service;

public interface LikeService {
    // 点赞文章
    void addLike(Integer articleId);
    
    // 取消点赞
    void removeLike(Integer articleId);
    
    // 检查是否点赞
    boolean isLiked(Integer articleId);
    
    // 获取文章点赞数
    Integer getLikeCount(Integer articleId);
}
