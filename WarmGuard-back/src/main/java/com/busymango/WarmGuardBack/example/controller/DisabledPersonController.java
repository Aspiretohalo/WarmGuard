package com.busymango.WarmGuardBack.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.busymango.WarmGuardBack.core.common.BaseResponse;
import com.busymango.WarmGuardBack.core.common.ResultUtils;
import com.busymango.WarmGuardBack.example.model.dto.DisabledPersonPageReq;
import com.busymango.WarmGuardBack.example.model.dto.DisabledPersonReq;
import com.busymango.WarmGuardBack.example.model.entity.DisabledPerson;
import com.busymango.WarmGuardBack.example.model.vo.DisabledPersonVO;
import com.busymango.WarmGuardBack.example.service.DisabledPersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 残疾人档案控制器
 *
 * @author caoyanghalo@qq.com
 */
@RestController
@RequestMapping("/disabled-person")
@RequiredArgsConstructor
@Tag(name = "残疾人档案", description = "DisabledPerson 相关接口")
public class DisabledPersonController {

    private final DisabledPersonService disabledPersonService;

    /** 新增 */
    @PostMapping("/add")
    @Operation(summary = "新增档案")
    public BaseResponse<Long> add(@Valid @RequestBody DisabledPersonReq req) {
        return ResultUtils.success(disabledPersonService.addDisabledPerson(req));
    }

    /** 删除 */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除档案")
    public BaseResponse<Boolean> delete(@PathVariable Long id) {
        return ResultUtils.success(disabledPersonService.removeById(id));
    }

    /** 修改 */
    @PutMapping("/update/{id}")
    @Operation(summary = "修改档案")
    public BaseResponse<Boolean> update(@PathVariable Long id,
                                        @Valid @RequestBody DisabledPersonReq req) {
        return ResultUtils.success(disabledPersonService.updateDisabledPerson(id, req));
    }

    /** 单条查询 */
    @GetMapping("/get/{id}")
    @Operation(summary = "根据 id 查询档案")
    public BaseResponse<DisabledPerson> get(@PathVariable Long id) {
        return ResultUtils.success(disabledPersonService.getById(id));
    }

    /** 分页查询 */
    @PostMapping("/page")
    @Operation(summary = "分页查询档案")
    public BaseResponse<Page<DisabledPerson>> page(@Valid @RequestBody DisabledPersonPageReq req) {
        return ResultUtils.success(disabledPersonService.pageDisabledPerson(req));
    }

    /** 下拉/列表：只返回 id + name */
    @PostMapping("/list")
    public BaseResponse<List<DisabledPerson>> listAll() {
        return ResultUtils.success(
                disabledPersonService.lambdaQuery()
                        .orderByDesc(DisabledPerson::getCreatedAt)
                        .list()
        );
    }

    @PostMapping("/count")
    public BaseResponse<Long> countPersons() {
        return ResultUtils.success(disabledPersonService.count());
    }
}
