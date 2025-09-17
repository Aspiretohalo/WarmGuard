package com.busymango.WarmGuardBack.user.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 已登录用户视图（脱敏）
 **/
@Data
public class LoginUserVO implements Serializable {

    /**
     * 用户 id
     */
    @ApiModelProperty(value = "用户 id")
    private Long id;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "用户账号")
    private String userAccount;

    @ApiModelProperty(value = "用户头像")
    private String userAvatar;

    @ApiModelProperty(value = "用户简介")
    private String profile;

    @ApiModelProperty(value = "用户手机号")
    private String phone;

    @ApiModelProperty(value = "用户邮箱")
    private String email;

    @ApiModelProperty(value = "用户性别")
    private String sex;

    @ApiModelProperty(value = "用户角色")
    private String role;

    @ApiModelProperty(value = "所在党组织ID")
    private Integer branchId;

    @ApiModelProperty(value = "党组织名称")
    private String branchName;

    @ApiModelProperty(value = "入党日期")
    private LocalDateTime joinDate;

    @ApiModelProperty(value = "党内职务")
    private String position;

    @ApiModelProperty(value = "记录创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "记录更新时间")
    private LocalDateTime updateTime;

    @ApiModelProperty(value = "登录凭证")
    private String jwt;

    @ApiModelProperty(value = "用户加入天数")
    private Long joinDays;
    private static final long serialVersionUID = 1L;
}