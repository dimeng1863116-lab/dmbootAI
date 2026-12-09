package com.example.dmboot.green.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.dmboot.entity.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 楼栋分项能耗记录（绿色建筑业务包）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bld_energy_record")
public class BldEnergyRecord extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 楼栋编码，如 A */
    private String buildingId;

    /** 楼栋名称 */
    private String buildingName;

    /** 记录时间 */
    private LocalDateTime recordTime;

    /** 暖通空调能耗 kWh */
    private BigDecimal hvacKwh;

    /** 照明能耗 kWh */
    private BigDecimal lightingKwh;

    /** 动力能耗 kWh */
    private BigDecimal powerKwh;

    /** 其他能耗 kWh */
    private BigDecimal otherKwh;

    /** 总能耗 kWh */
    private BigDecimal totalKwh;

    /** 传统基准能耗 kWh */
    private BigDecimal baselineKwh;

    /** AI 优化后能耗 kWh */
    private BigDecimal optimizedKwh;

    /** 电价单价（元/kWh） */
    private BigDecimal electricityPrice;

    /** 碳排因子（kgCO2/kWh） */
    private BigDecimal carbonFactor;
}
