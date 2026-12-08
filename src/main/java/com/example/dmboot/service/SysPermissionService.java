package com.example.dmboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.dmboot.entity.SysPermission;
import com.example.dmboot.vo.PermissionTreeVO;

import java.util.List;

public interface SysPermissionService extends IService<SysPermission> {
    List<PermissionTreeVO> getPermissionTree();
    void deletePermissionById(Long id);
}