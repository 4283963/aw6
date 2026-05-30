package com.factory.monitor.controller;

import com.factory.monitor.common.Result;
import com.factory.monitor.entity.AreaConfig;
import com.factory.monitor.service.AreaConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/area-config")
@RequiredArgsConstructor
public class AreaConfigController {

    private final AreaConfigService areaConfigService;

    @GetMapping
    public Result<List<AreaConfig>> listAll() {
        return Result.success(areaConfigService.findAll());
    }

    @GetMapping("/{areaName}")
    public Result<AreaConfig> getByAreaName(@PathVariable String areaName) {
        return areaConfigService.findByAreaName(areaName)
                .map(Result::success)
                .orElse(Result.error(404, "区域配置不存在: " + areaName));
    }

    @PostMapping
    public Result<AreaConfig> createOrUpdate(@Valid @RequestBody AreaConfig config) {
        return Result.success(areaConfigService.save(config));
    }

    @DeleteMapping("/{areaName}")
    public Result<Void> delete(@PathVariable String areaName) {
        areaConfigService.deleteByAreaName(areaName);
        return Result.success();
    }
}
