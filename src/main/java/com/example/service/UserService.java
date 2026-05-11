package com.example.service;

import com.example.pojo.Result;
import com.example.pojo.User;
import java.util.List;

public interface UserService {
    // 根据用户名查询角色
    User findByUserName(String username);

    // 注册
    void register(String username, String md5String);

    // 更新
    void update(User user);

    // 更新用户头像
    void updateAvatar(String updateAvatar);

    // 修改密码
    void updatePwd(String newPwd);
    
    // 获取所有用户列表
    List<User> getAllUsers();
    
    // 禁用/启用用户
    void updateUserStatus(Integer userId, Integer status);
}