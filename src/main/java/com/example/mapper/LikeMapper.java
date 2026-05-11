package com.example.mapper;

import com.example.pojo.Like;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LikeMapper {
    // 新增点赞
    void insert(Like like);
    
    // 取消点赞
    void delete(Integer articleId, Integer userId);
    
    // 检查是否点赞
    Like selectByArticleIdAndUserId(Integer articleId, Integer userId);
    
    // 根据文章ID查询点赞数
    Integer countByArticleId(Integer articleId);
}
