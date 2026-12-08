package com.example.dmboot.security.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.dmboot.entity.SysUser;
import com.example.dmboot.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 从数据库加载用户及其权限字符。
 *
 * <p>权限字符来自 sys_permission.perms，经过 sys_user_role / sys_role_permission
 * 两张关联表聚合（SysUserMapper.selectPermsByUserId），直接作为
 * GrantedAuthority，供 @PreAuthorize("hasAuthority('system:user:view')") 使用。
 * 用户 status 约定：1=正常，其他值一律视为禁用，登录时直接拒绝。</p>
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final SysUserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        List<SimpleGrantedAuthority> authorities = userMapper.selectPermsByUserId(user.getId())
                .stream()
                .map(SimpleGrantedAuthority::new)
                .toList();

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities)
                // status=1 正常；0 或其他值禁用（同时会让 AuthenticationManager 拒绝登录）
                .disabled(user.getStatus() == null || user.getStatus() != 1)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .build();
    }
}
