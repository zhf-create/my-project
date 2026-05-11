package com.example.anno;

import com.example.validation.StateValidation;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

//自定义注解
@Documented
@Target({ FIELD })
@Retention(RUNTIME)
@Constraint(validatedBy = {StateValidation.class})//指定提供校验规则的类
public @interface State {  //大部分都是调用的@NotEmpety代码的内容
    String message() default "state参数的值只能是已发布或者草稿";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
