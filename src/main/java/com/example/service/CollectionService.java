package com.example.service;

import com.example.pojo.Collection;

import java.util.List;

public interface CollectionService {
    // 收藏文章
    void addCollection(Integer articleId);
    
    // 取消收藏
    void removeCollection(Integer articleId);
    
    // 检查是否收藏
    boolean isCollected(Integer articleId);
    
    // 获取用户收藏列表
    List<Collection> getCollectionsByUserId();
}
