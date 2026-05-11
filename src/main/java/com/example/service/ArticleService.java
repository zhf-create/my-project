package com.example.service;


import com.example.pojo.Article;
import com.example.pojo.PageBean;

public interface ArticleService {

    //新增文章
    void add(Article article);

    //条件分页列表查询
    PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state);

    // 按ID查询详情
    Article findById(Integer id);

    // 按标题查询详情
    Article findByTitle(String title);

    // 搜索文章
    PageBean<Article> search(Integer pageNum, Integer pageSize, String keyword);

    //根据id更新文章内容
    void update(Article article);

    //根据id删除文章
    void delete(Integer id);
    
    // 获取用户文章列表
    PageBean<Article> getUserArticles(Integer pageNum, Integer pageSize);
}
