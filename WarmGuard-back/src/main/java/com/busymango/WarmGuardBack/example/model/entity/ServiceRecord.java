package com.busymango.WarmGuardBack.example.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 服务记录表
 * @TableName service_record
 */
@TableName(value ="service_record")
@Data
public class ServiceRecord {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联残疾人ID
     */
    @TableField(value = "person_id")
    private Long personId;

    /**
     * 残疾人姓名（冗余）
     */
    @TableField(value = "person_name")
    private String personName;

    /**
     * 服务类型
     */
    @TableField(value = "service_type")
    private String serviceType;

    /**
     * 服务内容
     */
    @TableField(value = "service_content")
    private String serviceContent;

    /**
     * 服务时间
     */
    @TableField(value = "service_time")
    private LocalDateTime serviceTime;

    /**
     * 服务提供者
     */
    @TableField(value = "service_provider")
    private String serviceProvider;

    /**
     * 备注
     */
    @TableField(value = "remarks")
    private String remarks;

    /**
     * 创建时间
     */
    @TableField(value = "created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at")
    private LocalDateTime updatedAt;
}