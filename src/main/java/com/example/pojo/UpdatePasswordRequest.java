package com.example.pojo;


import lombok.Data;

@Data
public class UpdatePasswordRequest {

    /**
     * 密码修改请求对象
     *
     * 为什么需要这个DTO？
     *
     * User 类中的 password 字段有 @JsonIgnore 注解，
     * 导致无法直接用 User 对象接收修改密码的请求。
     *
     * 这个 DTO 专门用于接收修改密码的三个参数：
     * - oldPwd: 原密码
     * - newPwd: 新密码
     * - rePwd: 确认新密码
     *
     * 注意：字段名要和前端发送的 JSON 字段名保持一致
     */
    private String oldPwd;  // 原密码
    private String newPwd;  // 新密码
    private String rePwd;   // 确认新密码


}
