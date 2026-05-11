package com.example.mapper;

import com.example.pojo.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {
    @Select("select * from user where username=#{username}")
    User findByUsername(String username);

    @Insert("insert into user(username,password,create_time,update_time)" +
            " values(#{username},#{password},now(),now())")
    void add(String username, String password);

    @Update("update user set nickname=#{nickname},email=#{email},update_time=#{updateTime} where id=#{id}")
    void update(User user);

    @Update("update user set user_pic=#{avatarUrl},update_time=now() where id=#{id}")
    void updateAvatar(@Param("avatarUrl") String avatarUrl, @Param("id") Integer id);

    @Update("update user set password=#{password},update_time=now() where id=#{id}")
    void updatePwd(@Param("password") String password, @Param("id") Integer id);
    
    // 获取所有用户列表
    @Select("select * from user")
    List<User> getAllUsers();
    
    // 更新用户状态
    @Update("update user set status=#{status},update_time=now() where id=#{userId}")
    void updateUserStatus(@Param("userId") Integer userId, @Param("status") Integer status);
}