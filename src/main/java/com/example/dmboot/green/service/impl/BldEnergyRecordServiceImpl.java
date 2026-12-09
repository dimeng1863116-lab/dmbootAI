package com.example.dmboot.green.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.green.entity.BldEnergyRecord;
import com.example.dmboot.green.mapper.BldEnergyRecordMapper;
import com.example.dmboot.green.service.BldEnergyRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BldEnergyRecordServiceImpl extends ServiceImpl<BldEnergyRecordMapper, BldEnergyRecord> implements BldEnergyRecordService {
}
