package com.example.dmboot.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.dmboot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识库切片（含 pgvector 向量列）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_knowledge_chunk")
public class AiKnowledgeChunk extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属文档 ID */
    private Long docId;

    /** 所属业务域（检索过滤） */
    private String domainId;

    /** 文档内切片序号 */
    private Integer chunkIndex;

    /** 切片文本 */
    private String content;

    /** 向量占位：Day 7 以 pgvector TypeHandler 落地 vector(1024)；pgvector 不可用时读 REAL[] 走应用内余弦。exist=false 保证 Day 1 编译不被向量类型阻塞 */
    @TableField(exist = false)
    private String embedding;

    /** 向量化模型标识 */
    private String embeddingModel;

    /** 切片 token 数（估算） */
    private Integer tokenCount;

    /** 切片字符数 */
    private Integer charCount;
}
