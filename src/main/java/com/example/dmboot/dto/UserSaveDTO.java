package com.example.dmboot.dto;

import lombok.Data;
import java.util.List;

@Data
public class UserSaveDTO {
    private Long id;
    private String username;
    private String password; // 修改时若为空则不修改密码
    private String nickname;
    /** 企业邮箱，可空；填了就必须格式正确 */
    private String email;
    private Integer status;
    private List<Long> roleIds; // 绑定的角色ID列表
}