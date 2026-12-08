package com.example.dmboot.controller;

import com.example.dmboot.entity.AuditLog;
import com.example.dmboot.service.AuditLogService;
import com.example.dmboot.common.result.Result;
import com.example.dmboot.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 系统操作日志查询：只查不写。日志由各业务接口调用 AuditLogService 写入，
 * 前端 recordAuditLog 不再使用（服务端记录才可信）。
 */
@RestController
@RequestMapping("/api/system/audit-logs")
@RequiredArgsConstructor
public class SysAuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    @PreAuthorize("hasAuthority('system:audit:view')")
    public Result<PageResult<AuditLog>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String action) {
        return Result.success(auditLogService.getPage(pageNum, pageSize, username, action));
    }
}
