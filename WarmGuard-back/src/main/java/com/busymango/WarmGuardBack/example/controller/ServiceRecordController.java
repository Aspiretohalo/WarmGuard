package com.busymango.WarmGuardBack.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.busymango.WarmGuardBack.core.common.BaseResponse;
import com.busymango.WarmGuardBack.core.common.ErrorCode;
import com.busymango.WarmGuardBack.core.common.ResultUtils;
import com.busymango.WarmGuardBack.core.exception.BusinessException;
import com.busymango.WarmGuardBack.example.model.dto.ServiceRecordPageReq;
import com.busymango.WarmGuardBack.example.model.dto.ServiceRecordReq;
import com.busymango.WarmGuardBack.example.model.entity.ServiceRecord;
import com.busymango.WarmGuardBack.example.service.ServiceRecordService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/service-record")
@RequiredArgsConstructor
@Tag(name = "服务记录", description = "ServiceRecord 相关接口")
public class ServiceRecordController {

    private final ServiceRecordService serviceRecordService;

    /** 新增 */
    @PostMapping("/add")
    @Operation(summary = "新增服务记录")
    public BaseResponse<Long> add(@Valid @RequestBody ServiceRecordReq req) {
        return ResultUtils.success(serviceRecordService.addServiceRecord(req));
    }

    /** 删除 */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除服务记录")
    public BaseResponse<Boolean> delete(@PathVariable Long id) {
        return ResultUtils.success(serviceRecordService.removeById(id));
    }

    /** 修改 */
    @PutMapping("/update/{id}")
    @Operation(summary = "修改服务记录")
    public BaseResponse<Boolean> update(@PathVariable Long id,
                                        @Valid @RequestBody ServiceRecordReq req) {
        return ResultUtils.success(serviceRecordService.updateServiceRecord(id, req));
    }

    /** 单条查询 */
    @GetMapping("/get/{id}")
    @Operation(summary = "根据 id 查询记录")
    public BaseResponse<ServiceRecord> get(@PathVariable Long id) {
        return ResultUtils.success(serviceRecordService.getById(id));
    }

    /** 分页查询 */
    @PostMapping("/page")
    @Operation(summary = "分页查询记录")
    public BaseResponse<Page<ServiceRecord>> page(@Valid @RequestBody ServiceRecordPageReq req) {
        return ResultUtils.success(serviceRecordService.pageServiceRecord(req));
    }

    /** 根据残疾人ID列表查询服务记录（详情页一次性拉取） */
    @PostMapping("/list-by-ids")
    @Operation(summary = "根据残疾人ID列表查询服务记录")
    public BaseResponse<List<ServiceRecord>> listByIds(@RequestBody List<Long> personIds) {
        if (personIds.isEmpty()) return ResultUtils.success(Collections.emptyList());
        return ResultUtils.success(serviceRecordService.listByIds(personIds));
    }

    /** 根据单个残疾人ID查询服务记录 */
    @PostMapping("/list-by-person")
    @Operation(summary = "根据残疾人ID查询服务记录")
    public BaseResponse<List<ServiceRecord>> listByPerson(@RequestBody Map<String, Long> map) {
        Long personId = map.get("personId");
        if (personId == null) throw new BusinessException(ErrorCode.PARAMS_ERROR);
        return ResultUtils.success(serviceRecordService.lambdaQuery()
                .eq(ServiceRecord::getPersonId, personId)
                .orderByDesc(ServiceRecord::getServiceTime)
                .list());
    }

    @PostMapping("/count")
    public BaseResponse<Long> countRecords() {
        return ResultUtils.success(serviceRecordService.count());
    }

    @PostMapping("/month-count")
    public BaseResponse<Long> monthCount() {
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        return ResultUtils.success(
                serviceRecordService.lambdaQuery().likeRight(ServiceRecord::getServiceTime, month).count()
        );
    }
}