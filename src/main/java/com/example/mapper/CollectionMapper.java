package com.example.mapper;

import com.example.pojo.Collection;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CollectionMapper {
    // 新增收藏
    void insert(Collection collection);
    
    // 取消收藏
    void delete(Integer articleId, Integer userId);
    
    // 检查是否收藏
    Collection selectByArticleIdAndUserId(Integer articleId, Integer userId);
    
    // 根据用户ID查询收藏列表
    List<Collection> selectByUserId(Integer userId);
}
