package com.example.dmboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.dmboot.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户ID查询拥有的全部权限字符（去重）
     */
    @Select("""
        SELECT DISTINCT p.perms
        FROM sys_permission p
        JOIN sys_role_permission rp ON p.id = rp.permission_id
        JOIN sys_user_role ur ON rp.role_id = ur.role_id
        WHERE ur.user_id = #{userId}
          AND p.del_flag = 0
          AND p.perms IS NOT NULL 
          AND p.perms != ''
    """)
    List<String> selectPermsByUserId(@Param("userId") Long userId);
}