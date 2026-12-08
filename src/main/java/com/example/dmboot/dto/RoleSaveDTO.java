package com.example.dmboot.dto;

import lombok.Data;
import java.util.List;

@Data
public class RoleSaveDTO {
    private Long id;
    private String roleName;
    private String roleKey;
    private List<Long> permissionIds; // 关联的菜单/权限ID列表
}