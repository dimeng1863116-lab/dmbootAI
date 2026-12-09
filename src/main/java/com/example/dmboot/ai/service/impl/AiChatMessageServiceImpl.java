package com.example.dmboot.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.ai.entity.AiChatMessage;
import com.example.dmboot.ai.mapper.AiChatMessageMapper;
import com.example.dmboot.ai.service.AiChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiChatMessageServiceImpl extends ServiceImpl<AiChatMessageMapper, AiChatMessage> implements AiChatMessageService {
}
