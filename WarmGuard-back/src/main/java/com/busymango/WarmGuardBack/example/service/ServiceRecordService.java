package com.busymango.WarmGuardBack.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.busymango.WarmGuardBack.example.model.dto.ServiceRecordPageReq;
import com.busymango.WarmGuardBack.example.model.dto.ServiceRecordReq;
import com.busymango.WarmGuardBack.example.model.entity.ServiceRecord;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author Admin
* @description 针对表【service_record(服务记录表)】的数据库操作Service
* @createDate 2025-09-17 01:09:18
*/
public interface ServiceRecordService extends IService<ServiceRecord> {
    Long addServiceRecord(ServiceRecordReq req);
    Boolean updateServiceRecord(Long id, ServiceRecordReq req);
    Page<ServiceRecord> pageServiceRecord(ServiceRecordPageReq req);
}
