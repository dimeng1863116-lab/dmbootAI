package com.example.dmboot.dto;

import lombok.Data;

@Data
public class LoginDTO {
    private String username;
    private String password;
    /** 验证码 id（GET /api/auth/captcha 返回）；连续失败满 5 次后必填 */
    private String captchaId;
    /** 验证码字符 */
    private String captcha;
}