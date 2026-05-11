package com.example.controller;

import com.example.pojo.Collection;
import com.example.pojo.Result;
import com.example.service.CollectionService;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/collection")
@Validated
public class CollectionController {
    @Autowired
    private CollectionService collectionService;
    
    // 收藏文章
    @PostMapping
    public Result<String> addCollection(@RequestParam @NotNull Integer articleId) {
        collectionService.addCollection(articleId);
        return Result.success("收藏成功");
    }
    
    // 取消收藏
    @DeleteMapping
    public Result<String> removeCollection(@RequestParam @NotNull Integer articleId) {
        collectionService.removeCollection(articleId);
        return Result.success("取消收藏成功");
    }
    
    // 检查是否收藏
    @GetMapping("/check")
    public Result<Boolean> checkCollection(@RequestParam @NotNull Integer articleId) {
        boolean isCollected = collectionService.isCollected(articleId);
        return Result.success(isCollected);
    }
    
    // 获取用户收藏列表
    @GetMapping
    public Result<List<Collection>> getCollections() {
        List<Collection> collections = collectionService.getCollectionsByUserId();
        return Result.success(collections);
    }
}
