package com.example.dmboot.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.ai.entity.AiKnowledgeDoc;
import com.example.dmboot.ai.mapper.AiKnowledgeDocMapper;
import com.example.dmboot.ai.service.AiKnowledgeDocService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiKnowledgeDocServiceImpl extends ServiceImpl<AiKnowledgeDocMapper, AiKnowledgeDoc> implements AiKnowledgeDocService {
}
