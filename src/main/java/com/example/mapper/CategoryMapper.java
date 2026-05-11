package com.example.mapper;

import com.example.pojo.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {

    //新增文章
    @Insert("insert into category(category_name,category_alias,create_user,create_time,update_time)" +
            "values (#{categoryName},#{categoryAlias},#{createUser},#{createTime},#{updateTime})")
    void add(Category category);

    //查询文章
    @Select("select * from category where create_user=#{id}")
    List<Category> select(Integer id);

    //获取文章分类信息
    @Select("select * from category where id=#{id}")
    Category findById(Integer id);

    //更新文章内容
    @Update("update category set category_name=#{categoryName},category_alias=#{categoryAlias},update_time=#{updateTime} where id=#{id}")
    void update(Category category);

    //删除文章分类
    @Delete("delete from category where id = #{id}")
    void delete(Integer id);
}
