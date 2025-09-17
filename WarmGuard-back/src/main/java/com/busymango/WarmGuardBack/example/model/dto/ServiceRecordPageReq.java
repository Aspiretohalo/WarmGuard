package com.busymango.WarmGuardBack.example.model.dto;

import com.busymango.WarmGuardBack.core.common.PageRequest;
import lombok.Data;

import java.io.Serializable;

@Data
public class ServiceRecordPageReq extends PageRequest implements Serializable {
    private String personName;      // 可按残疾人筛选
    private String serviceType;
    private String serviceProvider;
}