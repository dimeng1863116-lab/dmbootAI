package com.example.dmboot.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.dmboot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识库文档（切片见 AiKnowledgeChunk）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_knowledge_doc")
public class AiKnowledgeDoc extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属业务域 */
    private String domainId;

    /** 文档标题 */
    private String title;

    /** 来源：upload / seed */
    private String sourceType;

    /** 原始文件名 */
    private String fileName;

    /** 文件字节数 */
    private Long fileSize;

    /** 内容哈希（去重/版本识别） */
    private String contentHash;

    /** 处理状态：pending / parsed / embedded / failed */
    private String status;

    /** 切片数量 */
    private Integer chunkCount;

    /** 处理失败原因 */
    private String errorMessage;
}
