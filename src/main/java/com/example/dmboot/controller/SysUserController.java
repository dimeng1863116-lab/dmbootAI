package com.example.dmboot.controller;

import com.example.dmboot.common.result.Result;
import com.example.dmboot.dto.UserSaveDTO;
import com.example.dmboot.service.AuditLogService;
import com.example.dmboot.service.SysUserService;
import com.example.dmboot.vo.PageResult;
import com.example.dmboot.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理：增删改查 + 分配角色。
 * 注意与 AuthAndUserController 里的 /api/user/list、/api/user/add 两个演示接口区分：
 * 那两个只是权限演示，这里才是真正落库的用户管理。
 */
@RestController
@RequestMapping("/api/system/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;
    private final AuditLogService auditLogService;

    @GetMapping
    @PreAuthorize("hasAuthority('system:user:view')")
    public Result<PageResult<UserVO>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(userService.getUserPage(pageNum, pageSize, keyword));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:view')")
    public Result<UserVO> detail(@PathVariable Long id) {
        return Result.success(userService.getUserDetail(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:user:add')")
    public Result<Void> add(@RequestBody UserSaveDTO dto) {
        dto.setId(null);
        userService.saveOrUpdateUser(dto);
        auditLogService.recordCurrent("新增用户", dto.getUsername(),
                "新建账号 " + dto.getUsername() + "，昵称 " + dto.getNickname(), "成功");
        return Result.success(null);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<Void> update(@PathVariable Long id, @RequestBody UserSaveDTO dto) {
        dto.setId(id);
        userService.saveOrUpdateUser(dto);
        auditLogService.recordCurrent("修改用户", dto.getUsername(),
                "修改账号 " + dto.getUsername() + "，状态 " + dto.getStatus(), "成功");
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        UserVO vo = userService.getUserDetail(id);
        userService.deleteUserById(id);
        auditLogService.recordCurrent("删除用户", vo == null ? String.valueOf(id) : vo.getUsername(),
                "删除账号 " + (vo == null ? id : vo.getUsername()), "成功");
        return Result.success(null);
    }
}
