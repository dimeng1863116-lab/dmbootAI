package com.example.dmboot.ai.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.dmboot.ai.entity.AiKnowledgeChunk;
import com.example.dmboot.ai.mapper.AiKnowledgeChunkMapper;
import com.example.dmboot.ai.service.AiKnowledgeChunkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiKnowledgeChunkServiceImpl extends ServiceImpl<AiKnowledgeChunkMapper, AiKnowledgeChunk> implements AiKnowledgeChunkService {
}
