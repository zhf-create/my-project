package com.example.service;

import com.example.pojo.Category;

import java.util.List;

public interface CategoryService {

    //新增文章分类
    void add(Category category);

    //查询
    List<Category> select();

    //获取文章基本信息
    Category findById(Integer id);

    //更新文章内容
    void update(Category category);

    //删除文章分类
    void delete(Integer id);
}
