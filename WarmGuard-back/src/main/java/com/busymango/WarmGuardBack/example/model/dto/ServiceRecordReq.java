package com.busymango.WarmGuardBack.example.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ServiceRecordReq implements Serializable {
    @NotNull
    private Long personId;
    @NotBlank
    private String serviceType;
    @NotBlank
    private String serviceContent;
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime serviceTime;
    @NotBlank
    private String serviceProvider;
    private String remarks;
}