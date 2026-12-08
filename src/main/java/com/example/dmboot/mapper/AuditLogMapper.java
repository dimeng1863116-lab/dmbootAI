package com.example.dmboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.dmboot.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {
}
