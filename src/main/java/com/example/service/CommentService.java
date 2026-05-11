package com.example.service;

import com.example.pojo.Comment;

import java.util.List;

public interface CommentService {
    // 新增评论
    void addComment(Comment comment);
    
    // 根据文章ID查询评论列表
    List<Comment> getCommentsByArticleId(Integer articleId);
    
    // 根据用户ID查询评论列表
    List<Comment> getCommentsByUserId(Integer userId);
    
    // 删除评论
    void deleteComment(Integer id);
}
