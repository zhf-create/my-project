package com.example.controller;

import com.example.pojo.Result;
import com.example.service.LikeService;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/like")
@Validated
public class LikeController {
    @Autowired
    private LikeService likeService;
    
    // 点赞文章
    @PostMapping
    public Result<String> addLike(@RequestParam @NotNull Integer articleId) {
        likeService.addLike(articleId);
        return Result.success("点赞成功");
    }
    
    // 取消点赞
    @DeleteMapping
    public Result<String> removeLike(@RequestParam @NotNull Integer articleId) {
        likeService.removeLike(articleId);
        return Result.success("取消点赞成功");
    }
    
    // 检查是否点赞
    @GetMapping("/check")
    public Result<Boolean> checkLike(@RequestParam @NotNull Integer articleId) {
        boolean isLiked = likeService.isLiked(articleId);
        return Result.success(isLiked);
    }
    
    // 获取文章点赞数
    @GetMapping("/count")
    public Result<Integer> getLikeCount(@RequestParam @NotNull Integer articleId) {
        Integer count = likeService.getLikeCount(articleId);
        return Result.success(count);
    }
}
