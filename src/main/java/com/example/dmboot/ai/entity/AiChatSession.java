package com.example.dmboot.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.dmboot.entity.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * AI 对话会话。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_chat_session")
public class AiChatSession extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属业务域 */
    private String domainId;

    /** 会话用户 ID */
    private Long userId;

    /** 会话用户名 */
    private String username;

    /** 会话标题 */
    private String title;

    /** active / archived */
    private String status;

    /** 最后一条消息时间 */
    private LocalDateTime lastMessageAt;
}
