package com.example.dmboot.ai.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 模型用量审计。追加型：每次模型调用一行，永不删除；兜底必须以 fallback=1 标记。
 */
@Data
@TableName("ai_token_usage")
public class AiTokenUsage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务域 */
    private String domainId;

    /** 会话 ID */
    private Long sessionId;

    /** 消息 ID */
    private Long messageId;

    /** 用户 ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 模型供应商，如 ark */
    private String provider;

    /** 模型/接入点标识 */
    private String modelName;

    /** fast / deep */
    private String modelTier;

    /** 输入 token 数 */
    private Integer promptTokens;

    /** 输出 token 数 */
    private Integer completionTokens;

    /** 总 token 数 */
    private Integer totalTokens;

    /** 调用耗时（毫秒） */
    private Long latencyMs;

    /** 是否命中缓存：1 是，0 否 */
    private Integer cacheHit;

    /** 是否兜底（演示/mock 降级）：1 是，0 否，管理端可见 */
    private Integer fallback;

    /** 兜底原因 */
    private String fallbackReason;

    /** success / error */
    private String status;

    /** 错误码（失败时） */
    private String errorCode;

    /** 创建时间（追加型审计表） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
