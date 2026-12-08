package com.example.dmboot.controller;

import com.example.dmboot.common.result.Result;
import com.example.dmboot.service.AuditLogService;
import com.example.dmboot.vo.PageResult;
import com.example.dmboot.entity.SysPermission;
import com.example.dmboot.service.SysPermissionService;
import com.example.dmboot.vo.PermissionTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.util.StringUtils;

import java.util.List;

/** 权限（菜单/按钮）管理：树形查询 + 增删改。 */
@RestController
@RequestMapping("/api/system/permissions")
@RequiredArgsConstructor
public class SysPermissionController {

    private final SysPermissionService permissionService;
    private final AuditLogService auditLogService;

    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:permission:view')")
    public Result<List<PermissionTreeVO>> tree() {
        return Result.success(permissionService.getPermissionTree());
    }

    @GetMapping
    @PreAuthorize("hasAuthority('system:permission:view')")
    public Result<PageResult<SysPermission>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysPermission::getName, keyword).or().like(SysPermission::getPerms, keyword);
        }
        wrapper.orderByAsc(SysPermission::getParentId).orderByAsc(SysPermission::getId);
        IPage<SysPermission> page = permissionService.page(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(PageResult.from(page));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:permission:add')")
    public Result<Void> add(@RequestBody SysPermission permission) {
        permission.setId(null);
        permissionService.save(permission);
        auditLogService.recordCurrent("新增权限", permission.getName(),
                "新增权限 " + permission.getName() + "（" + permission.getPerms() + "）", "成功");
        return Result.success(null);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:permission:edit')")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysPermission permission) {
        permission.setId(id);
        permissionService.updateById(permission);
        auditLogService.recordCurrent("修改权限", permission.getName(),
                "修改权限 " + permission.getName() + "（" + permission.getPerms() + "）", "成功");
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:permission:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        SysPermission permission = permissionService.getById(id);
        permissionService.deletePermissionById(id);
        auditLogService.recordCurrent("删除权限",
                permission == null ? String.valueOf(id) : permission.getName(),
                "删除权限 " + (permission == null ? id : permission.getName()), "成功");
        return Result.success(null);
    }
}
