package com.example.dmboot.ai.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * AI 对话消息。追加型：不逻辑删除、不更新；重试生成新行并以 retryOfMessageId 对账，
 * 会话归档（AiChatSession.status）负责隐藏历史。
 */
@Data
@TableName("ai_chat_message")
public class AiChatMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属会话 ID */
    private Long sessionId;

    /** user / assistant / system / tool */
    private String role;

    /** 消息文本（Markdown） */
    private String content;

    /** 工具调用载荷（JSON 文本） */
    private String toolCalls;

    /** 工具结果载荷（JSON 文本） */
    private String toolResult;

    /** 渲染类型：METRIC / TABLE / CHART / TEXT */
    private String renderType;

    /** 模型档位：fast / deep */
    private String modelTier;

    /** 实际调用模型/接入点标识 */
    private String modelName;

    /** done / error / cancelled */
    private String status;

    /** 重试对账：指向被重试的消息 ID */
    private Long retryOfMessageId;

    /** 输入 token 数 */
    private Integer promptTokens;

    /** 输出 token 数 */
    private Integer completionTokens;

    /** 创建时间（追加型表，仅此一列时间） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
