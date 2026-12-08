package com.example.dmboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.dmboot.dto.RoleSaveDTO;
import com.example.dmboot.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {
    void saveOrUpdateRole(RoleSaveDTO dto);
    void deleteRoleById(Long id);
    List<Long> getPermissionIdsByRoleId(Long roleId);
}