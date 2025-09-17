package com.busymango.WarmGuardBack.example.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class DisabledPersonReq implements Serializable {
    @NotBlank
    private String name;
    @NotNull
    private String gender;   // 男/女
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd", lenient = OptBoolean.TRUE) // 关键
    @JsonDeserialize(using = LocalDateDeserializer.class)          // 可选，更稳
    private LocalDate birthDate;
    @NotNull
    private Integer age;
    @NotBlank
    private String idCard;      // 自定义注解或 Hibernate @Pattern
    @NotBlank
    private String disabilityType;
    @NotNull
    private String disabilityLevel;      // 一级/二级/三级/四级
    @NotBlank
    @Pattern(regexp = "^1[3-9]\\d{9}$")
    private String phone;
    @NotBlank
    private String address;
    @NotBlank
    private String emergencyContact;
    @NotBlank
    @Pattern(regexp = "^1[3-9]\\d{9}$")
    private String emergencyPhone;
    private String remarks;
}
