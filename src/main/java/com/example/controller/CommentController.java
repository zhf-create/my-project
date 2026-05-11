package com.example.controller;

import com.example.pojo.Comment;
import com.example.pojo.Result;
import com.example.service.CommentService;
import com.example.util.ThreadLocalUtil;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comment")
@Validated
public class CommentController {
    @Autowired
    private CommentService commentService;
    
    // 新增评论
    @PostMapping
    public Result<String> addComment(@RequestBody Comment comment) {
        commentService.addComment(comment);
        return Result.success("评论成功");
    }
    
    // 根据文章ID查询评论列表
    @GetMapping("/article/{articleId}")
    public Result<List<Comment>> getCommentsByArticleId(@PathVariable @NotNull Integer articleId) {
        List<Comment> comments = commentService.getCommentsByArticleId(articleId);
        return Result.success(comments);
    }
    
    // 根据用户ID查询评论列表
    @GetMapping("/user")
    public Result<List<Comment>> getCommentsByUserId() {
        // 从ThreadLocal中获取用户ID
        Map<String, Object> userMap = (Map<String, Object>) ThreadLocalUtil.get();
        Integer userId = (Integer) userMap.get("id");
        List<Comment> comments = commentService.getCommentsByUserId(userId);
        return Result.success(comments);
    }
    
    // 删除评论
    @DeleteMapping("/{id}")
    public Result<String> deleteComment(@PathVariable @NotNull Integer id) {
        commentService.deleteComment(id);
        return Result.success("删除评论成功");
    }
}
