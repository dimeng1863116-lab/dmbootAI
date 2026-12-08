package com.example.dmboot.dto;

import lombok.Data;

/** 修改密码请求：用户名取登录态，不信任请求体里的任何身份字段。 */
@Data
public class ChangePasswordDTO {
    private String oldPassword;
    private String newPassword;
}
