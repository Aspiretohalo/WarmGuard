package com.busymango.WarmGuardBack.user.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息表
 * @TableName user
 */
@TableName(value ="user")
@Data
public class User {
    /**
     * 用户ID，主键，自增
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 用户账号，使用手机号作为账号
     */
    private String userAccount;

    /**
     * 用户密码，使用MD5加密
     */
    private String userPassword;

    /**
     * 用户角色：admin 或 user
     */
    private String role;

    /**
     * 逻辑删除标记：0-未删除，1-已删除
     */
    private Integer deleteFlag;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 删除时间
     */
    private LocalDateTime deleteTime;

    @TableField(exist = false)
    private String jwt;
}