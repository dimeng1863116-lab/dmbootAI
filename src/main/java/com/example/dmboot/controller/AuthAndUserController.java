package com.example.dmboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.dmboot.common.result.Result;
import com.example.dmboot.dto.ChangePasswordDTO;
import com.example.dmboot.dto.LoginDTO;
import com.example.dmboot.entity.SysRole;
import com.example.dmboot.entity.SysUser;
import com.example.dmboot.mapper.SysRoleMapper;
import com.example.dmboot.mapper.SysUserMapper;
import com.example.dmboot.security.captcha.CaptchaService;
import com.example.dmboot.security.service.LoginAttemptService;
import com.example.dmboot.service.AuditLogService;
import com.example.dmboot.security.util.JwtUtils;
import com.example.dmboot.service.SysPermissionService;
import com.example.dmboot.service.SysUserService;
import com.example.dmboot.vo.PermissionTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthAndUserController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final LoginAttemptService loginAttemptService;
    private final CaptchaService captchaService;
    private final AuditLogService auditLogService;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionService permissionService;
    private final SysUserService userService;

    // 0. 图形验证码：登录失败满 5 次后前端才请求并展示，平时不出现
    @GetMapping("/auth/captcha")
    public Result<CaptchaService.Captcha> captcha() {
        return Result.success(captchaService.generate());
    }

    // 1. 登录接口
    @PostMapping("/auth/login")
    public ResponseEntity<Result<Map<String, Object>>> login(@RequestBody LoginDTO dto) {
        String username = dto.getUsername();

        // 连续失败满 5 次后必须附带验证码（验证码错误也算一次失败）
        if (loginAttemptService.isCaptchaRequired(username)) {
            if (!captchaService.validate(dto.getCaptchaId(), dto.getCaptcha())) {
                loginAttemptService.recordFailure(username);
                auditLogService.record(username, "登录", "系统登录", "验证码错误或已过期", "失败");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Result.fail(401, "验证码错误或已过期",
                                Map.<String, Object>of("captchaRequired", true)));
            }
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, dto.getPassword()));
        } catch (DisabledException e) {
            // 账号被禁用：记一条日志，交给全局异常处理返回 HTTP 403
            auditLogService.record(username, "登录", "系统登录", "账号已被禁用", "失败");
            throw e;
        } catch (BadCredentialsException e) {
            loginAttemptService.recordFailure(username);
            auditLogService.record(username, "登录", "系统登录", "用户名或密码错误", "失败");
            // 失败响应里带 captchaRequired，前端据此决定是否展示验证码；
            // 这里直接返回 ResponseEntity 而不是抛给全局处理，因为全局处理拿不到用户名，
            // 算不出该用户是否已满 5 次。HTTP 状态仍与业务码一致（401）。
            boolean captchaRequired = loginAttemptService.isCaptchaRequired(username);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Result.fail(401, "用户名或密码错误",
                            Map.<String, Object>of("captchaRequired", captchaRequired)));
        }

        loginAttemptService.reset(username);
        auditLogService.record(username, "登录", "系统登录", "登录成功", "成功");
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtUtils.generateToken(username);

        // 获取该用户的权限列表返回给前端
        UserDetails user = (UserDetails) authentication.getPrincipal();
        List<String> permissions = user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();

        SysUser sysUser = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        List<SysRole> roles = roleMapper.selectRolesByUserId(sysUser.getId());

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", sysUser.getId());
        userInfo.put("username", sysUser.getUsername());
        userInfo.put("nickname", sysUser.getNickname());
        userInfo.put("email", sysUser.getEmail());
        userInfo.put("roles", roles.stream().map(SysRole::getRoleKey).toList());
        userInfo.put("roleNames", roles.stream().map(SysRole::getRoleName).toList());

        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("user", userInfo);
        map.put("permissions", permissions);
        return ResponseEntity.ok(Result.success(map));
    }

    // 2. 当前登录用户信息（前端刷新后恢复登录态用）
    @GetMapping("/auth/me")
    public Result<Map<String, Object>> me() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        SysUser sysUser = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (sysUser == null) {
            return Result.fail(401, "用户不存在");
        }
        List<SysRole> roles = roleMapper.selectRolesByUserId(sysUser.getId());
        List<String> permissions = userMapper.selectPermsByUserId(sysUser.getId());

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", sysUser.getId());
        userInfo.put("username", sysUser.getUsername());
        userInfo.put("nickname", sysUser.getNickname());
        userInfo.put("email", sysUser.getEmail());
        userInfo.put("status", sysUser.getStatus());
        userInfo.put("roles", roles.stream().map(SysRole::getRoleKey).toList());
        userInfo.put("roleNames", roles.stream().map(SysRole::getRoleName).toList());
        userInfo.put("permissions", permissions);
        return Result.success(userInfo);
    }

    // 3. 当前用户的菜单树（只含目录/菜单，按权限过滤，按钮级权限不进菜单）
    @GetMapping("/auth/menus")
    public Result<List<PermissionTreeVO>> menus() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        SysUser sysUser = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (sysUser == null) {
            return Result.fail(401, "用户不存在");
        }
        Set<String> perms = userMapper.selectPermsByUserId(sysUser.getId())
                .stream().collect(Collectors.toSet());
        List<PermissionTreeVO> tree = permissionService.getPermissionTree();
        return Result.success(filterMenuTree(tree, perms));
    }

    /**
     * 保留规则：目录（type=1）本身无 perms，只要它下面还有可见子节点就保留；
     * 菜单（type=2）只有用户拥有其 perms（或 perms 为空）时保留；
     * 按钮（type=3）不进菜单。
     */
    private List<PermissionTreeVO> filterMenuTree(List<PermissionTreeVO> nodes, Set<String> perms) {
        List<PermissionTreeVO> result = new ArrayList<>();
        for (PermissionTreeVO node : nodes) {
            if (node.getType() != null && node.getType() == 3) {
                continue;
            }
            List<PermissionTreeVO> children = node.getChildren() == null
                    ? List.of()
                    : filterMenuTree(node.getChildren(), perms);
            boolean selfVisible = node.getPerms() == null || node.getPerms().isBlank()
                    || perms.contains(node.getPerms());
            if (selfVisible || !children.isEmpty()) {
                PermissionTreeVO copy = new PermissionTreeVO();
                copy.setId(node.getId());
                copy.setParentId(node.getParentId());
                copy.setName(node.getName());
                copy.setType(node.getType());
                copy.setPerms(node.getPerms());
                copy.setPath(node.getPath());
                copy.setComponent(node.getComponent());
                copy.setChildren(children);
                result.add(copy);
            }
        }
        return result;
    }

    // 4. 修改密码：当前登录用户凭旧密码改自己的密码，用户名取登录态，不信任请求体。
    // /api/auth/** 在过滤器层放行，这里必须自己校验登录态，未登录返回 401。
    @PostMapping("/auth/change-password")
    public Result<Void> changePassword(@RequestBody ChangePasswordDTO dto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return Result.fail(401, "请先登录");
        }
        String username = auth.getName();
        try {
            userService.changePassword(username, dto.getOldPassword(), dto.getNewPassword());
        } catch (IllegalArgumentException e) {
            auditLogService.record(username, "修改密码", "账号安全", "修改密码失败：" + e.getMessage(), "失败");
            throw e;
        }
        auditLogService.record(username, "修改密码", "账号安全", "修改登录密码成功", "成功");
        return Result.success(null);
    }

    // 5. 权限受保护的业务接口（示例）
    @GetMapping("/user/list")
    @PreAuthorize("hasAuthority('system:user:view')")
    public Result<String> getUserList() {
        return Result.success("用户列表获取成功！");
    }

    @PostMapping("/user/add")
    @PreAuthorize("hasAuthority('system:user:add')")
    public Result<String> addUser() {
        return Result.success("添加用户成功！");
    }
}
