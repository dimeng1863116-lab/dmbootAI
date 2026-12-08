package com.example.dmboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.entity.AuditLog;
import com.example.dmboot.entity.SysRole;
import com.example.dmboot.entity.SysUser;
import com.example.dmboot.mapper.AuditLogMapper;
import com.example.dmboot.mapper.SysRoleMapper;
import com.example.dmboot.mapper.SysUserMapper;
import com.example.dmboot.service.AuditLogService;
import com.example.dmboot.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl extends ServiceImpl<AuditLogMapper, AuditLog> implements AuditLogService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;

    @Override
    public void record(String username, String action, String target, String details, String status) {
        AuditLog log = new AuditLog();
        log.setUsername(username);
        log.setRole(resolveRoleName(username));
        log.setAction(action);
        log.setTarget(target);
        log.setDetails(details);
        log.setStatus(status);
        log.setCreatedAt(LocalDateTime.now());
        save(log);
    }

    @Override
    public void recordCurrent(String action, String target, String details, String status) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        record(username, action, target, details, status);
    }

    @Override
    public PageResult<AuditLog> getPage(long pageNum, long pageSize, String username, String action) {
        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(AuditLog::getUsername, username);
        }
        if (StringUtils.hasText(action)) {
            wrapper.like(AuditLog::getAction, action);
        }
        wrapper.orderByDesc(AuditLog::getId);
        IPage<AuditLog> page = page(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.from(page);
    }

    /** 操作人的第一角色显示名；用户不存在（登录失败）时返回空串。 */
    private String resolveRoleName(String username) {
        if (!StringUtils.hasText(username)) {
            return "";
        }
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (user == null) {
            return "";
        }
        List<SysRole> roles = roleMapper.selectRolesByUserId(user.getId());
        return roles.isEmpty() ? "" : roles.get(0).getRoleName();
    }
}
