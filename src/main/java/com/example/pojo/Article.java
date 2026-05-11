package com.example.pojo;


import com.example.anno.State;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

@Data
public class Article {
    private Integer id;

    // 标题：新增和更新都校验
    @NotEmpty(message = "文章标题不能为空", groups = {Add.class, Update.class})
    @Pattern(regexp = "^\\S{1,30}$", message = "标题必须是1-30位非空字符")
    private String title;

    // 内容：新增和更新都校验
    @NotEmpty(message = "文章内容不能为空", groups = {Add.class, Update.class})
    private String content;

    // 封面：新增和更新都校验
    private String coverImg;

    // 状态：新增和更新都校验
    @State(groups = {Add.class, Update.class})
    private String state;

    // 分类ID：新增和更新都校验
    @NotNull(message = "分类ID不能为空", groups = {Add.class, Update.class})
    private Integer categoryId;

    private Integer createUser;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 分组接口
    public interface Add {}
    public interface Update {}
}
