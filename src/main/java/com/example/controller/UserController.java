package com.example.controller;

import com.example.pojo.*;
import com.example.service.UserService;
import com.example.util.JwtUtil;
import com.example.util.Md5Util;
import com.example.util.RedisService;
import com.example.util.ThreadLocalUtil;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.URL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.util.StringUtils;
import java.util.List;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/user")
@Validated
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private RedisService redisService;

    @PostMapping("/register")
    public Result register(@RequestBody RegisterRequest request) {
        // 对用户名进行 trim
        String username = request.getUsername() != null ? request.getUsername().trim() : null;
        String password = request.getPassword();

        System.out.println("trim后用户名: '" + username + "'");
        System.out.println("用户名长度: " + (username == null ? 0 : username.length()));

        // 校验（trim后可能变短，所以先trim再校验）
        if (username == null || !username.matches("^\\S{5,16}$")) {
            return Result.error("用户名必须是5-16位非空字符");
        }
        if (password == null || !password.matches("^\\S{5,16}$")) {
            return Result.error("密码必须是5-16位非空字符");
        }


        // 注册逻辑
        User u = userService.findByUserName(username);
        if (u == null) {
            userService.register(username, password);
            return Result.success();
        } else {
            return Result.error("用户名已被占用");
        }
    }

    @PostMapping("/login")
    public Result login(@RequestBody LoginRequest request) {
        // trim 处理
        String username = request.getUsername() != null ? request.getUsername().trim() : null;
        String password = request.getPassword();

        System.out.println("登录用户名: '" + username + "', 长度: " + (username == null ? 0 : username.length()));

        // 校验
        if (username == null || !username.matches("^\\S{5,16}$")) {
            return Result.error("用户名必须是5-16位非空字符");
        }
        if (password == null || !password.matches("^\\S{5,16}$")) {
            return Result.error("密码必须是5-16位非空字符");
        }

        User user = userService.findByUserName(username);
        if (user == null) {
            return Result.error("用户名错误或不存在");
        }

        if (Md5Util.getMD5String(password).equals(user.getPassword())) {
            // 生成 token 逻辑...
            long version = 0;
            try {
                String versionKey = "user:version:" + user.getId();
                String versionStr = redisService.get(versionKey);
                if (versionStr == null) {
                    redisService.set(versionKey, "0", 30, TimeUnit.DAYS);
                } else {
                    version = Long.parseLong(versionStr);
                }
            } catch (Exception e) {
                System.out.println("Redis 不可用，使用默认版本号: " + e.getMessage());
                version = 0;
            }

            Map<String, Object> claims = new HashMap<>();
            claims.put("id", user.getId());
            claims.put("username", user.getUsername());
            claims.put("version", version);

            String token = JwtUtil.genToken(claims);
            return Result.success(token);
        }
        return Result.error("密码错误");
    }

    @GetMapping("/userInfo")
    public Result userInfo(){
        Map<String,Object> map = ThreadLocalUtil.get();
        String username = (String) map.get("username");
        User user = userService.findByUserName(username);
        return Result.success(user);
    }

    /**
     * 修改用户信息（不含密码）
     */
    @PutMapping("/update")
    public Result update(@RequestBody User user) {
        // 从 ThreadLocal 获取当前用户名
        Map<String, Object> map = ThreadLocalUtil.get();
        String username = (String) map.get("username");

        // 设置用户名（确保修改的是当前用户）
        user.setUsername(username);
        // 确保不修改密码
        user.setPassword(null);

        userService.update(user);
        return Result.success("修改成功");
    }

    /**
     * 修改密码（统一使用这个方法）
     */
    @PostMapping("/updatePwd")
    public Result updatePassword(@RequestBody UpdatePasswordRequest request) {
        // 校验参数
        String oldPwd = request.getOldPwd();
        String newPwd = request.getNewPwd();
        String rePwd = request.getRePwd();

        if (!StringUtils.hasLength(oldPwd) || !StringUtils.hasLength(newPwd) || !StringUtils.hasLength(rePwd)) {
            return Result.error("缺少必要参数");
        }

        // 校验新密码格式
        if (!newPwd.matches("^\\S{5,16}$")) {
            return Result.error("新密码必须是5-16位非空字符");
        }

        // 新密码与确认密码是否一致
        if (!rePwd.equals(newPwd)) {
            return Result.error("两次填写的新密码不一致");
        }

        // 获取当前用户
        Map<String, Object> map = ThreadLocalUtil.get();
        String username = (String) map.get("username");
        User loginUser = userService.findByUserName(username);

        // 原密码是否正确
        if (!loginUser.getPassword().equals(Md5Util.getMD5String(oldPwd))) {
            return Result.error("原密码错误");
        }

        // 新密码不能与原密码相同
        if (oldPwd.equals(newPwd)) {
            return Result.error("新密码不能与原密码相同");
        }

        // 更新密码
        userService.updatePwd(newPwd);

        // 密码修改成功，版本号自增
        String versionKey = "user:version:" + loginUser.getId();
        if (redisService.get(versionKey) == null) {
            redisService.set(versionKey, "1", 30, TimeUnit.DAYS);
        } else {
            redisService.increment(versionKey);
        }

        return Result.success("密码修改成功");
    }

    @PatchMapping("/updateAvatar")
    public Result updateAvatar(@RequestParam @URL String avatarUrl) {
        userService.updateAvatar(avatarUrl);
        return Result.success();
    }
    
    // 获取所有用户列表（管理员功能）
    @GetMapping("/all")
    public Result getAllUsers() {
        List<User> users = userService.getAllUsers();
        return Result.success(users);
    }
    
    // 更新用户状态（管理员功能）
    @PutMapping("/status")
    public Result updateUserStatus(@RequestParam @NotNull Integer userId, @RequestParam @NotNull Integer status) {
        userService.updateUserStatus(userId, status);
        return Result.success("用户状态更新成功");
    }
}