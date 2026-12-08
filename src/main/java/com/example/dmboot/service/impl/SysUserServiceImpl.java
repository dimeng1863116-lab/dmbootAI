package com.example.dmboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.dto.UserSaveDTO;
import com.example.dmboot.entity.SysRole;
import com.example.dmboot.entity.SysUser;
import com.example.dmboot.entity.SysUserRole;
import com.example.dmboot.mapper.SysRoleMapper;
import com.example.dmboot.mapper.SysUserMapper;
import com.example.dmboot.mapper.SysUserRoleMapper;
import com.example.dmboot.service.SysUserService;
import com.example.dmboot.vo.PageResult;
import com.example.dmboot.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    /** 企业邮箱格式：可选，填了就必须符合基本格式（交给全局处理转 400）。 */
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateUser(UserSaveDTO dto) {
        if (StringUtils.hasText(dto.getEmail())) {
            String email = dto.getEmail().trim();
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                throw new IllegalArgumentException("企业邮箱格式不正确");
            }
            dto.setEmail(email);
        }
        SysUser user = new SysUser();
        BeanUtils.copyProperties(dto, user);

        if (dto.getId() == null) {
            // 新增用户默认必须有密码并加密
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
            save(user);
        } else {
            // 修改用户时，如果前端传了新密码则加密更新，没传则不更新密码
            if (StringUtils.hasText(dto.getPassword())) {
                user.setPassword(passwordEncoder.encode(dto.getPassword()));
            } else {
                user.setPassword(null);
            }
            updateById(user);
            // 清理旧角色关系
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
        }

        // 重新分配用户角色关系
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            for (Long roleId : dto.getRoleIds()) {
                userRoleMapper.insert(new SysUserRole(user.getId(), roleId));
            }
        }
    }

    @Override
    public void changePassword(String username, String oldPassword, String newPassword) {
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            throw new IllegalArgumentException("原密码和新密码不能为空");
        }
        SysUser user = getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("原密码不正确");
        }
        if (newPassword.length() < 8) {
            throw new IllegalArgumentException("新密码至少 8 位");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
    }

    @Override
    public UserVO getUserDetail(Long id) {
        SysUser user = getById(id);
        if (user == null) return null;

        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);

        List<SysRole> roles = roleMapper.selectRolesByUserId(id);
        vo.setRoleIds(roles.stream().map(SysRole::getId).toList());
        vo.setRoleNames(roles.stream().map(SysRole::getRoleName).toList());
        return vo;
    }

    @Override
    public List<UserVO> getUserList() {
        return list().stream().map(u -> getUserDetail(u.getId())).toList();
    }

    @Override
    public PageResult<UserVO> getUserPage(long pageNum, long pageSize, String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysUser::getUsername, keyword).or().like(SysUser::getNickname, keyword)
                    .or().like(SysUser::getEmail, keyword);
        }
        wrapper.orderByDesc(SysUser::getId);
        IPage<SysUser> page = page(new Page<>(pageNum, pageSize), wrapper);
        // 复用 getUserDetail，顺带带出每个用户的角色（roleIds/roleNames）
        PageResult<UserVO> result = new PageResult<>();
        result.setRecords(page.getRecords().stream().map(u -> getUserDetail(u.getId())).toList());
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setPages(page.getPages());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUserById(Long id) {
        removeById(id); // MyBatis-Plus 自动触发逻辑删除 (@TableLogic)
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id));
    }
}