package com.busymango.WarmGuardBack.example.model.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class DisabledPersonVO implements Serializable {
    private Long id;
    private String name;          // 残疾人姓名
    private String idCard;        // 身份证号（可选）
}
