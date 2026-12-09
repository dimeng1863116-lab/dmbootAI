package com.example.dmboot.green.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.green.entity.BldEnvRecord;
import com.example.dmboot.green.mapper.BldEnvRecordMapper;
import com.example.dmboot.green.service.BldEnvRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BldEnvRecordServiceImpl extends ServiceImpl<BldEnvRecordMapper, BldEnvRecord> implements BldEnvRecordService {
}
