package com.example.dmboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.dto.RoleSaveDTO;
import com.example.dmboot.entity.SysRole;
import com.example.dmboot.entity.SysRolePermission;
import com.example.dmboot.entity.SysUserRole;
import com.example.dmboot.mapper.SysPermissionMapper;
import com.example.dmboot.mapper.SysRoleMapper;
import com.example.dmboot.mapper.SysRolePermissionMapper;
import com.example.dmboot.mapper.SysUserRoleMapper;
import com.example.dmboot.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysPermissionMapper permissionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateRole(RoleSaveDTO dto) {
        SysRole role = new SysRole();
        BeanUtils.copyProperties(dto, role);
        saveOrUpdate(role);

        // 清理原有关联
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>().eq(SysRolePermission::getRoleId, role.getId()));

        // 重新分配权限
        if (dto.getPermissionIds() != null && !dto.getPermissionIds().isEmpty()) {
            for (Long permId : dto.getPermissionIds()) {
                rolePermissionMapper.insert(new SysRolePermission(role.getId(), permId));
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoleById(Long id) {
        removeById(id);
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>().eq(SysRolePermission::getRoleId, id));
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, id));
    }

    @Override
    public List<Long> getPermissionIdsByRoleId(Long roleId) {
        return permissionMapper.selectPermissionIdsByRoleId(roleId);
    }
}