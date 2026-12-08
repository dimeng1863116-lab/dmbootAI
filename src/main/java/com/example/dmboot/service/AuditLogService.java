package com.example.dmboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.dmboot.entity.AuditLog;
import com.example.dmboot.vo.PageResult;

public interface AuditLogService extends IService<AuditLog> {

    /** 记录一条日志（调用方显式传操作人）。 */
    void record(String username, String action, String target, String details, String status);

    /** 记录一条日志，操作人取当前登录用户。 */
    void recordCurrent(String action, String target, String details, String status);

    /** 分页查询（按 id 倒序，即时间倒序）。 */
    PageResult<AuditLog> getPage(long pageNum, long pageSize, String username, String action);
}
