package com.example.service.impl;

import com.example.exception.BusinessException;
import com.example.mapper.ArticleMapper;
import com.example.mapper.CategoryMapper;
import com.example.pojo.Article;
import com.example.pojo.Category;
import com.example.pojo.PageBean;
import com.example.service.ArticleService;
import com.example.util.ThreadLocalUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryMapper categoryMapper;  // 注入 CategoryMapper


    @Override
    public void add(Article article) {
        // 检查文章表是否为空，如果为空则重置自增计数器
        int count = articleMapper.countArticles();
        if (count == 0) {
            articleMapper.resetAutoIncrement();
        }

        // 设置创建人ID
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");

        // 检查分类是否存在且属于当前用户（大于 1000 的 ID 表示常见分类，特殊处理）
        if (article.getCategoryId() <= 1000) {
            Category category = categoryMapper.findById(article.getCategoryId());
            if (category == null) {
                throw new BusinessException("分类不存在，请创建分类");
            }
            if (!category.getCreateUser().equals(userId)) {
                throw new BusinessException("不能使用其他用户的分类");
            }
        }
        article.setCreateUser(userId);

        // 设置时间
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());

        articleMapper.add(article);
    }

    @Override
    public PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state) {
        //1. 创建PageBean对象
        PageBean<Article> pb = new PageBean<>();
        //2. 开启分页查询 PageHelper
        PageHelper.startPage(pageNum, pageSize);
        //3. 调用mapper
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        List<Article> as = articleMapper.list(userId, categoryId, state);
        //Page中提供了方法，可以获取PageHelper分页查询后 得到的总记录条数和当前页数据
        Page<Article> p = (Page<Article>) as;
        //把数据填充到PageBean对象中
        pb.setTotal(p.getTotal());
        pb.setItems(p.getResult());
        return pb;
    }

    // 按ID查询详情
    @Override
    public Article findById(Integer id) {
        return articleMapper.findById(id);
    }

    // 按标题查询详情
    @Override
    public Article findByTitle(String title) {
        return articleMapper.findByTitle(title);
    }

    @Override
    public PageBean<Article> search(Integer pageNum, Integer pageSize, String keyword) {
        //1. 创建PageBean对象
        PageBean<Article> pb = new PageBean<>();
        //2. 开启分页查询 PageHelper
        PageHelper.startPage(pageNum, pageSize);
        //3. 调用mapper
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        List<Article> as = articleMapper.search(userId, keyword);
        //Page中提供了方法，可以获取PageHelper分页查询后 得到的总记录条数和当前页数据
        Page<Article> p = (Page<Article>) as;
        //把数据填充到PageBean对象中
        pb.setTotal(p.getTotal());
        pb.setItems(p.getResult());
        return pb;
    }

//    //用id更新文章
    @Override
    public void update(Article article) {
        //查看id是否存在
        Article existing = articleMapper.findById(article.getId());
        if (existing == null) {
            throw new BusinessException("要更新的文章不存在");
        }
        //返回更新时间
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.update(article);
    }

    @Override
    public void delete(Integer id) {
        Article existing = articleMapper.findById(id);
        if (existing == null) {
            throw new BusinessException("要删除的文章不存在");
        }else {
            articleMapper.delete(id);
        }
    }
    
    @Override
    public PageBean<Article> getUserArticles(Integer pageNum, Integer pageSize) {
        //1. 创建PageBean对象
        PageBean<Article> pb = new PageBean<>();
        //2. 开启分页查询 PageHelper
        PageHelper.startPage(pageNum, pageSize);
        //3. 调用mapper
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        List<Article> as = articleMapper.selectByUserId(userId);
        //Page中提供了方法，可以获取PageHelper分页查询后 得到的总记录条数和当前页数据
        Page<Article> p = (Page<Article>) as;
        //把数据填充到PageBean对象中
        pb.setTotal(p.getTotal());
        pb.setItems(p.getResult());
        return pb;
    }


}