package com.example.dmboot.controller;

import com.example.dmboot.common.result.Result;
import com.example.dmboot.service.AuditLogService;
import com.example.dmboot.vo.PageResult;
import com.example.dmboot.dto.RoleSaveDTO;
import com.example.dmboot.entity.SysRole;
import com.example.dmboot.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.util.StringUtils;

import java.util.List;

/** 角色管理：增删改查 + 给角色分配权限（菜单/按钮 ID 列表）。 */
@RestController
@RequestMapping("/api/system/roles")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;
    private final AuditLogService auditLogService;

    @GetMapping
    @PreAuthorize("hasAuthority('system:role:view')")
    public Result<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysRole::getRoleName, keyword).or().like(SysRole::getRoleKey, keyword);
        }
        wrapper.orderByDesc(SysRole::getId);
        IPage<SysRole> page = roleService.page(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(PageResult.from(page));
    }

    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('system:role:view')")
    public Result<List<Long>> permissionIds(@PathVariable Long id) {
        return Result.success(roleService.getPermissionIdsByRoleId(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:role:add')")
    public Result<Void> add(@RequestBody RoleSaveDTO dto) {
        dto.setId(null);
        roleService.saveOrUpdateRole(dto);
        auditLogService.recordCurrent("新增角色", dto.getRoleName(),
                "新建角色 " + dto.getRoleName() + "（" + dto.getRoleKey() + "）", "成功");
        return Result.success(null);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:edit')")
    public Result<Void> update(@PathVariable Long id, @RequestBody RoleSaveDTO dto) {
        dto.setId(id);
        roleService.saveOrUpdateRole(dto);
        auditLogService.recordCurrent("修改角色", dto.getRoleName(),
                "修改角色 " + dto.getRoleName() + "（" + dto.getRoleKey() + "）", "成功");
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        SysRole role = roleService.getById(id);
        roleService.deleteRoleById(id);
        auditLogService.recordCurrent("删除角色", role == null ? String.valueOf(id) : role.getRoleName(),
                "删除角色 " + (role == null ? id : role.getRoleName()), "成功");
        return Result.success(null);
    }
}
