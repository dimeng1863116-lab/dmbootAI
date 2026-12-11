package com.example.dmboot.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.dmboot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 业务域配置。SPI 插件的运行期开关与默认档位以本表为准。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_domain_config")
public class AiDomainConfig extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务域唯一标识，如 energy-platform */
    private String domainId;

    /** 业务域名称 */
    private String name;

    /** 业务域说明 */
    private String description;

    /** 启停：1 启用，0 停用 */
    private Integer enabled;

    /** 默认模型档位：fast / deep */
    private String defaultModelTier;

    /** Text2SQL 开关（按域）：1 开，0 关 */
    private Integer text2sqlEnabled;

    /** 域级扩展配置（JSON 文本） */
    private String configJson;
}
