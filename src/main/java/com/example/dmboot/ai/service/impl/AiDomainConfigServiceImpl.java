package com.example.dmboot.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.ai.entity.AiDomainConfig;
import com.example.dmboot.ai.mapper.AiDomainConfigMapper;
import com.example.dmboot.ai.service.AiDomainConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiDomainConfigServiceImpl extends ServiceImpl<AiDomainConfigMapper, AiDomainConfig> implements AiDomainConfigService {
}
