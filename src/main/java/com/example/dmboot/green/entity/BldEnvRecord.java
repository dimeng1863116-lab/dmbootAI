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
 * 楼栋环境监测记录（绿色建筑业务包）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bld_env_record")
public class BldEnvRecord extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 楼栋编码 */
    private String buildingId;

    /** 楼栋名称 */
    private String buildingName;

    /** 楼层 */
    private String floor;

    /** 区域 */
    private String zone;

    /** 记录时间 */
    private LocalDateTime recordTime;

    /** 室外温度 ℃ */
    private BigDecimal outdoorTemp;

    /** 室内温度 ℃ */
    private BigDecimal indoorTemp;

    /** 湿度 %RH */
    private BigDecimal humidity;

    /** CO2 浓度 ppm */
    private BigDecimal co2Ppm;

    /** PM2.5 μg/m³ */
    private BigDecimal pm25;

    /** TVOC mg/m³ */
    private BigDecimal tvoc;

    /** PMV 热舒适指标 */
    private BigDecimal pmv;

    /** 新风阀开度 % */
    private BigDecimal freshAirValvePct;
}
