package com.busymango.WarmGuardBack.example.model.dto;

import com.busymango.WarmGuardBack.core.common.PageRequest;
import lombok.Data;

import java.io.Serializable;

@Data
public class DisabledPersonPageReq extends PageRequest implements Serializable {
    private String name;
    private String idCard;
    private String disabilityType;
    private String disabilityLevel;
}