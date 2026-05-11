package com.example.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Comment {
    private Integer id;
    private String content;
    private Integer articleId;
    private Integer userId;
    private Integer parentId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
