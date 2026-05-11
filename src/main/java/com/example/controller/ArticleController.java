package com.example.controller;

import com.example.pojo.Article;
import com.example.pojo.PageBean;
import com.example.pojo.Result;
import com.example.service.ArticleService;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @PostMapping
    public Result add(@RequestBody @Validated(Article.Add.class) Article article){
        articleService.add(article);
        return Result.success();
    }

    //分页查询文章列表
    @GetMapping
    public Result<PageBean<Article>> list(
            Integer pageNum,
            Integer pageSize,
            //RequestParam(required = false)就是让 categoryId，state这两个参数可以写，可以null
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String state){
        PageBean<Article> pb=articleService.list(pageNum,pageSize,categoryId,state);
        return Result.success(pb);
    }

    // 按ID查询详情
    @GetMapping("/{id}")
    public Result<Article> getById(@PathVariable Integer id) {
        Article article = articleService.findById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }
        return Result.success(article);
    }

    //  按标题查询详情
    @GetMapping("/search")
    public Result<PageBean<Article>> search(
            Integer pageNum,
            Integer pageSize,
            @RequestParam String keyword) {
        PageBean<Article> pb = articleService.search(pageNum, pageSize, keyword);
        return Result.success(pb);
    }

    //  按标题查询详情（保留旧接口）
    @GetMapping("/search/title")
    public Result<Article> getByTitle(@RequestParam String title) {
        Article article = articleService.findByTitle(title);
        if (article == null) {
            return Result.error("文章不存在");
        }
        return Result.success(article);
    }
    
    // 获取用户文章列表
    @GetMapping("/user")
    public Result<PageBean<Article>> getUserArticles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageBean<Article> pb = articleService.getUserArticles(pageNum, pageSize);
        return Result.success(pb);
    }

//    //按分类表id更新文章
    @PutMapping("/{id}")
    public Result update(@PathVariable Integer id, @RequestBody @Validated(Article.Update.class) Article article) {
        // ID 直接从 article 对象中获取
        article.setId(id);
        articleService.update(article);
        return Result.success();
    }

    //删除表
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable @NotNull(message = "文章ID不能为空") Integer id){
        articleService.delete(id);
        return Result.success();
    }
}
