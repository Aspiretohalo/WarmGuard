package com.busymango.WarmGuardBack.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.busymango.WarmGuardBack.core.common.ErrorCode;
import com.busymango.WarmGuardBack.core.exception.BusinessException;
import com.busymango.WarmGuardBack.example.model.dto.ServiceRecordPageReq;
import com.busymango.WarmGuardBack.example.model.dto.ServiceRecordReq;
import com.busymango.WarmGuardBack.example.model.entity.DisabledPerson;
import com.busymango.WarmGuardBack.example.model.entity.ServiceRecord;
import com.busymango.WarmGuardBack.example.service.DisabledPersonService;
import com.busymango.WarmGuardBack.example.service.ServiceRecordService;
import com.busymango.WarmGuardBack.example.mapper.ServiceRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
* @author Admin
* @description 针对表【service_record(服务记录表)】的数据库操作Service实现
* @createDate 2025-09-17 01:09:18
*/
@Service
@RequiredArgsConstructor
public class ServiceRecordServiceImpl extends ServiceImpl<ServiceRecordMapper, ServiceRecord>
        implements ServiceRecordService {

    private final DisabledPersonService personService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addServiceRecord(ServiceRecordReq req) {
        // 校验残疾人是否存在
        DisabledPerson person = personService.getById(req.getPersonId());
        if (person == null) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "残疾人档案不存在");

        ServiceRecord entity = new ServiceRecord();
        BeanUtils.copyProperties(req, entity);
        entity.setPersonName(person.getName()); // 冗余姓名
        save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateServiceRecord(Long id, ServiceRecordReq req) {
        ServiceRecord origin = getById(id);
        if (origin == null) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);

        DisabledPerson person = personService.getById(req.getPersonId());
        if (person == null) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "残疾人档案不存在");

        ServiceRecord entity = new ServiceRecord();
        BeanUtils.copyProperties(req, entity);
        entity.setId(id);
        entity.setPersonName(person.getName());
        return updateById(entity);
    }

    @Override
    public Page<ServiceRecord> pageServiceRecord(ServiceRecordPageReq req) {
        LambdaQueryWrapper<ServiceRecord> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.isNotBlank(req.getPersonName()),
                        ServiceRecord::getPersonName, req.getPersonName())   // 模糊查询
                .like(StringUtils.isNotBlank(req.getServiceType()),
                        ServiceRecord::getServiceType, req.getServiceType())
                .like(StringUtils.isNotBlank(req.getServiceProvider()),
                        ServiceRecord::getServiceProvider, req.getServiceProvider())
                .orderByDesc(ServiceRecord::getServiceTime);

        return page(new Page<>(req.getCurrent(), req.getPageSize()), wrapper);
    }
}




