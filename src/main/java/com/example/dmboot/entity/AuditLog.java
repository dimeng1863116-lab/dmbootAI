package com.example.dmboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统操作日志（审计日志）。只追加不修改、不逻辑删除，
 * createdAt 即操作时间，由 AuditLogService 写入时赋值。
 */
@Data
@TableName("audit_log")
public class AuditLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作人用户名 */
    private String username;

    /** 操作人角色（第一角色显示名，如“系统管理员”；登录失败且用户不存在时为空） */
    private String role;

    /** 操作动作，如 登录 / 新增用户 / 删除角色 */
    private String action;

    /** 操作目标，如被操作的账号、角色名 */
    private String target;

    /** 详细说明，如“新建账号 zhangsan，昵称 张三” */
    private String details;

    /** 执行状态：成功 / 失败 */
    private String status;

    private LocalDateTime createdAt;
}
