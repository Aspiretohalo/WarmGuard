package com.busymango.WarmGuardBack.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.enums.SqlKeyword;
import com.busymango.WarmGuardBack.core.common.BaseResponse;
import com.busymango.WarmGuardBack.core.common.ResultUtils;
import com.busymango.WarmGuardBack.example.model.entity.DisabledPerson;
import com.busymango.WarmGuardBack.example.model.entity.ServiceRecord;
import com.busymango.WarmGuardBack.example.service.DisabledPersonService;
import com.busymango.WarmGuardBack.example.service.ServiceRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final DisabledPersonService personService;
    private final ServiceRecordService recordService;

    @PostMapping("/total-persons")
    public BaseResponse<Long> totalPersons() {
        return ResultUtils.success(personService.count());
    }

    @PostMapping("/total-services")
    public BaseResponse<Long> totalServices() {
        return ResultUtils.success(recordService.count());
    }

    @PostMapping("/monthly-services")
    public BaseResponse<Long> monthlyServices() {
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        return ResultUtils.success(
                recordService.lambdaQuery()
                        .likeRight(ServiceRecord::getServiceTime, month)
                        .count()
        );
    }

    @PostMapping("/disability-category")
    public BaseResponse<Map<String, Long>> disabilityCategory() {
        // 1. 原生 QueryWrapper
        QueryWrapper<DisabledPerson> qw = new QueryWrapper<>();
        qw.select("disability_type", "COUNT(*) AS count")
                .groupBy("disability_type")
                .orderByAsc("disability_type");

        // 2. 返回 List<Map<String, Object>>
        List<Map<String, Object>> list = personService.listMaps(qw);

        // 3. 转 Map
        Map<String, Long> map = list.stream()
                .collect(Collectors.toMap(
                        m -> (String) m.get("disability_type"),
                        m -> (Long) m.get("count"),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
        return ResultUtils.success(map);
    }

    @PostMapping("/monthly-service-stats")
    public BaseResponse<Map<String, Long>> monthlyServiceStats() {
        QueryWrapper<ServiceRecord> qw = new QueryWrapper<>();
        qw.select("DATE_FORMAT(service_time,'%Y-%m') AS month", "COUNT(*) AS count")
                .groupBy("month")
                .orderByAsc("month");

        List<Map<String, Object>> list = recordService.listMaps(qw);
        Map<String, Long> map = list.stream()
                .collect(Collectors.toMap(
                        m -> (String) m.get("month"),
                        m -> (Long) m.get("count"),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
        return ResultUtils.success(map);
    }

    @PostMapping("/service-type")
    public BaseResponse<Map<String, Long>> serviceType() {
        QueryWrapper<ServiceRecord> qw = new QueryWrapper<>();
        qw.select("service_type", "COUNT(*) AS count")
                .groupBy("service_type");

        List<Map<String, Object>> list = recordService.listMaps(qw);
        Map<String, Long> map = list.stream()
                .collect(Collectors.toMap(
                        m -> (String) m.get("service_type"),
                        m -> (Long) m.get("count"),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
        return ResultUtils.success(map);
    }

    @PostMapping("/disability-level")
    public BaseResponse<Map<String, Long>> disabilityLevel() {
        QueryWrapper<DisabledPerson> qw = new QueryWrapper<>();
        qw.select("disability_level", "COUNT(*) AS count")
                .groupBy("disability_level");

        List<Map<String, Object>> list = personService.listMaps(qw);
        Map<String, Long> map = list.stream()
                .collect(Collectors.toMap(
                        m -> (String) m.get("disability_level"),
                        m -> (Long) m.get("count"),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
        return ResultUtils.success(map);
    }
}