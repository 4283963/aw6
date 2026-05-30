package com.factory.monitor.controller;

import com.factory.monitor.common.Result;
import com.factory.monitor.entity.AlertEvent;
import com.factory.monitor.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public Result<List<AlertEvent>> listAll() {
        return Result.success(alertService.findAllAlerts());
    }

    @GetMapping("/recent")
    public Result<List<AlertEvent>> listRecent(
            @RequestParam(defaultValue = "24") int hours) {
        return Result.success(alertService.findRecentAlerts(hours));
    }

    @GetMapping("/area/{area}")
    public Result<List<AlertEvent>> listByArea(@PathVariable String area) {
        return Result.success(alertService.findAlertsByArea(area));
    }
}
