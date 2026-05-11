package com.example.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.Default;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

import java.time.LocalDateTime;

@Data   //作用是因为添加了Lombok依赖，使用该注解可以不用手动添加get,pot
public class Category {
    @NotNull(message = "分类id不能为空",groups = Update.class)
    private Integer id;//主键ID
    @NotEmpty(message = "分类名称不能为空")  //当为空时，反馈给用户的是该项不能为空的字段
    private String categoryName;//分类名称
    @NotEmpty(message = "分类别名不能为空")
    private String categoryAlias;//分类别名
    private Integer createUser;//创建人ID
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")  //转换日期格式
    private LocalDateTime createTime;//创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;//更新时间


    //如果说某个校验项没有指定分组，默认属于Default分组
    //分组之间可以继承，A extends B 那么A中拥有B中所有的校验项
    public interface Add extends Default {

    }

    public interface Update extends Default{

    }
}


