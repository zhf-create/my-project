package com.example.pojo;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;  // 没有 @JsonIgnore
}