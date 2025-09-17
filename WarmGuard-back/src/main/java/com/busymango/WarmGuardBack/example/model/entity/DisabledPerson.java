package com.busymango.WarmGuardBack.example.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 残疾人档案表
 * @TableName disabled_person
 */
@TableName(value ="disabled_person")
@Data
public class DisabledPerson {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 姓名
     */
    @TableField(value = "name")
    private String name;

    /**
     * 性别
     */
    @TableField(value = "gender")
    private Object gender;

    /**
     * 出生日期
     */
    @TableField(value = "birth_date")
    private LocalDate birthDate;

    /**
     * 年龄
     */
    @TableField(value = "age")
    private Integer age;

    /**
     * 身份证号
     */
    @TableField(value = "id_card")
    private String idCard;

    /**
     * 残疾类别
     */
    @TableField(value = "disability_type")
    private String disabilityType;

    /**
     * 残疾等级
     */
    @TableField(value = "disability_level")
    private Object disabilityLevel;

    /**
     * 联系电话
     */
    @TableField(value = "phone")
    private String phone;

    /**
     * 家庭住址
     */
    @TableField(value = "address")
    private String address;

    /**
     * 紧急联系人姓名
     */
    @TableField(value = "emergency_contact")
    private String emergencyContact;

    /**
     * 紧急联系电话
     */
    @TableField(value = "emergency_phone")
    private String emergencyPhone;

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