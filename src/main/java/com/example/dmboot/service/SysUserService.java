package com.example.dmboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.dmboot.dto.UserSaveDTO;
import com.example.dmboot.entity.SysUser;
import com.example.dmboot.vo.PageResult;
import com.example.dmboot.vo.UserVO;

import java.util.List;

public interface SysUserService extends IService<SysUser> {
    void saveOrUpdateUser(UserSaveDTO dto);
    /** 修改自己的登录密码：校验旧密码，错误抛 IllegalArgumentException（全局处理转 400）。 */
    void changePassword(String username, String oldPassword, String newPassword);
    UserVO getUserDetail(Long id);
    List<UserVO> getUserList();
    PageResult<UserVO> getUserPage(long pageNum, long pageSize, String keyword);
    void deleteUserById(Long id);
}