package com.example.mapper;

import com.example.pojo.Article;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ArticleMapper {


    //新增文章
    @Insert("insert into article(title, content, cover_img, state, category_id, create_user, create_time, update_time) " +
            "values(#{title}, #{content}, #{coverImg}, #{state}, #{categoryId}, #{createUser}, #{createTime}, #{updateTime})")
    void add(Article article);

    //按照文章标题获取文章内容：用动态sql，也就是xml接口来写
    List<Article> list(@Param("userId") Integer userId,
                       @Param("categoryId") Integer categoryId,
                       @Param("state") String state);

    // 按ID查询详情
    @Select("select * from article where id = #{id}")
    Article findById(Integer id);

    // 按标题查询详情
    @Select("select * from article where title = #{title}")
    Article findByTitle(String title);

    // 搜索文章
    List<Article> search(@Param("userId") Integer userId, @Param("keyword") String keyword);

    //根据category_id更新文章
    @Update("update article set title=#{title}, content=#{content}, " +
            "cover_img=#{coverImg}, state=#{state}, category_id=#{categoryId}, " +
            "update_time=#{updateTime} where id=#{id}")
    void update(Article article);

    //根据id删除文章
    @Delete("delete from article where id = #{id}")
    void delete(Integer id);
    
    // 根据用户ID查询文章列表
    List<Article> selectByUserId(@Param("userId") Integer userId);
    
    // 检查文章表是否为空
    @Select("SELECT COUNT(*) FROM article")
    int countArticles();
    
    // 重置文章表自增计数器
    @Update("ALTER TABLE article AUTO_INCREMENT = 1")
    void resetAutoIncrement();
}
