package com.example.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Like {
    private Integer id;
    private Integer articleId;
    private Integer userId;
    private LocalDateTime createTime;
}
