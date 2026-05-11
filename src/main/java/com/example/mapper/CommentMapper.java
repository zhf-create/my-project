package com.example.mapper;

import com.example.pojo.Comment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CommentMapper {
    // 新增评论
    void insert(Comment comment);
    
    // 根据文章ID查询评论列表
    List<Comment> selectByArticleId(Integer articleId);
    
    // 根据用户ID查询评论列表
    List<Comment> selectByUserId(Integer userId);
    
    // 删除评论
    void delete(Integer id);
}
