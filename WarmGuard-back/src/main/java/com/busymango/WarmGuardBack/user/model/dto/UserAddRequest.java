package com.busymango.WarmGuardBack.user.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 用户创建请求
 *
 * @author caoyanghalo@qq.com
 */
@Data
public class UserAddRequest implements Serializable {
    @NotBlank
    private String userAccount;

    @NotBlank
    private String userPassword;

    @NotBlank
    private String role;
}