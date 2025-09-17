package com.busymango.WarmGuardBack.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.busymango.WarmGuardBack.core.common.ErrorCode;
import com.busymango.WarmGuardBack.core.exception.BusinessException;
import com.busymango.WarmGuardBack.example.model.dto.DisabledPersonPageReq;
import com.busymango.WarmGuardBack.example.model.dto.DisabledPersonReq;
import com.busymango.WarmGuardBack.example.model.entity.DisabledPerson;
import com.busymango.WarmGuardBack.example.model.vo.DisabledPersonVO;
import com.busymango.WarmGuardBack.example.service.DisabledPersonService;
import com.busymango.WarmGuardBack.example.mapper.DisabledPersonMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.Period;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Admin
 * @description 针对表【disabled_person(残疾人档案表)】的数据库操作Service实现
 * @createDate 2025-09-17 01:09:18
 */
@Service
@RequiredArgsConstructor
public class DisabledPersonServiceImpl extends ServiceImpl<DisabledPersonMapper, DisabledPerson>
        implements DisabledPersonService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addDisabledPerson(DisabledPersonReq req) {
        // 身份证唯一校验
        boolean exist = lambdaQuery().eq(DisabledPerson::getIdCard, req.getIdCard()).count() > 0;
        if (exist) throw new BusinessException(ErrorCode.OPERATION_ERROR, "身份证号已存在");

        DisabledPerson entity = new DisabledPerson();
        BeanUtils.copyProperties(req, entity);
        // 年龄可自动计算（可选）
        entity.setAge(Period.between(entity.getBirthDate(), LocalDate.now()).getYears());
        save(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateDisabledPerson(Long id, DisabledPersonReq req) {
        DisabledPerson origin = getById(id);
        if (origin == null) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);

        // 若改了身份证需判重
        if (!origin.getIdCard().equals(req.getIdCard())) {
            boolean exist = lambdaQuery().eq(DisabledPerson::getIdCard, req.getIdCard()).count() > 0;
            if (exist) throw new BusinessException(ErrorCode.OPERATION_ERROR, "身份证号已存在");
        }

        DisabledPerson entity = new DisabledPerson();
        BeanUtils.copyProperties(req, entity);
        entity.setId(id);
        entity.setAge(Period.between(entity.getBirthDate(), LocalDate.now()).getYears());
        return updateById(entity);
    }

    @Override
    public Page<DisabledPerson> pageDisabledPerson(DisabledPersonPageReq req) {
        LambdaQueryWrapper<DisabledPerson> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(req.getName()), DisabledPerson::getName, req.getName())
                .like(StringUtils.hasText(req.getIdCard()), DisabledPerson::getIdCard, req.getIdCard())
                .eq(StringUtils.hasText(req.getDisabilityType()), DisabledPerson::getDisabilityType, req.getDisabilityType())
                .eq(StringUtils.hasText(req.getDisabilityLevel()), DisabledPerson::getDisabilityLevel, req.getDisabilityLevel())
                .orderByDesc(DisabledPerson::getCreatedAt);
        return page(new Page<>(req.getCurrent(), req.getPageSize()), wrapper);
    }

    @Override
    public List<DisabledPersonVO> listAllForSelect() {
        // 按创建时间倒序
        List<DisabledPerson> persons = lambdaQuery()
                .orderByDesc(DisabledPerson::getCreatedAt)
                .list();

        // 拷贝为 VO
        return persons.stream()
                .map(p -> {
                    DisabledPersonVO vo = new DisabledPersonVO();
                    vo.setId(p.getId());
                    vo.setName(p.getName());
                    vo.setIdCard(p.getIdCard());   // 如不需要可去掉
                    return vo;
                })
                .collect(Collectors.toList());
    }
}


