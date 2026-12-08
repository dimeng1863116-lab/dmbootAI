package com.example.dmboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.entity.SysPermission;
import com.example.dmboot.entity.SysRolePermission;
import com.example.dmboot.mapper.SysPermissionMapper;
import com.example.dmboot.mapper.SysRolePermissionMapper;
import com.example.dmboot.service.SysPermissionService;
import com.example.dmboot.vo.PermissionTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    private final SysRolePermissionMapper rolePermissionMapper;

    @Override
    public List<PermissionTreeVO> getPermissionTree() {
        // 1. 查询全部未删除的权限节点
        List<SysPermission> allList = list();

        // 2. 转为 VO 列表
        List<PermissionTreeVO> voList = allList.stream().map(p -> {
            PermissionTreeVO vo = new PermissionTreeVO();
            BeanUtils.copyProperties(p, vo);
            // parentId 为 null 时按顶级节点处理；Collectors.groupingBy 遇到 null key 会抛 NPE
            if (vo.getParentId() == null) {
                vo.setParentId(0L);
            }
            return vo;
        }).toList();

        // 3. 高效内存构建树结构 (O(n) 复杂度)
        Map<Long, List<PermissionTreeVO>> parentMap = voList.stream()
                .collect(Collectors.groupingBy(PermissionTreeVO::getParentId));

        voList.forEach(node -> node.setChildren(parentMap.getOrDefault(node.getId(), new ArrayList<>())));

        // 顶级节点 (parentId 为 0)
        return parentMap.getOrDefault(0L, new ArrayList<>());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermissionById(Long id) {
        removeById(id);
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>().eq(SysRolePermission::getPermissionId, id));
    }
}
