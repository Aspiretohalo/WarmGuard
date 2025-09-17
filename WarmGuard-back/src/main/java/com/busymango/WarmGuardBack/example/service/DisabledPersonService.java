package com.busymango.WarmGuardBack.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.busymango.WarmGuardBack.example.model.dto.DisabledPersonPageReq;
import com.busymango.WarmGuardBack.example.model.dto.DisabledPersonReq;
import com.busymango.WarmGuardBack.example.model.entity.DisabledPerson;
import com.baomidou.mybatisplus.extension.service.IService;
import com.busymango.WarmGuardBack.example.model.vo.DisabledPersonVO;

import java.util.List;

/**
* @author Admin
* @description 针对表【disabled_person(残疾人档案表)】的数据库操作Service
* @createDate 2025-09-17 01:09:18
*/
public interface DisabledPersonService extends IService<DisabledPerson> {
    Long addDisabledPerson(DisabledPersonReq req);

    Boolean updateDisabledPerson(Long id, DisabledPersonReq req);

    Page<DisabledPerson> pageDisabledPerson(DisabledPersonPageReq req);

    List<DisabledPersonVO> listAllForSelect();
}
