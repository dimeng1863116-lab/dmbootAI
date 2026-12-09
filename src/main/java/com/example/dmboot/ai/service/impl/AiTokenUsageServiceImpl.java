package com.example.dmboot.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.ai.entity.AiTokenUsage;
import com.example.dmboot.ai.mapper.AiTokenUsageMapper;
import com.example.dmboot.ai.service.AiTokenUsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiTokenUsageServiceImpl extends ServiceImpl<AiTokenUsageMapper, AiTokenUsage> implements AiTokenUsageService {
}
