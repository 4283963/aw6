package com.factory.monitor.controller;

import com.factory.monitor.common.Result;
import com.factory.monitor.dto.AreaSummaryDTO;
import com.factory.monitor.dto.SensorDataDTO;
import com.factory.monitor.entity.SensorData;
import com.factory.monitor.service.SensorDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SensorDataController {

    private final SensorDataService sensorDataService;

    @PostMapping("/sensor-data/batch")
    public Result<List<SensorData>> batchSave(@Valid @RequestBody List<SensorDataDTO> dataList) {
        List<SensorData> saved = sensorDataService.batchSave(dataList);
        return Result.success(saved);
    }

    @GetMapping("/areas/summary")
    public Result<List<AreaSummaryDTO>> getAreasSummary(
            @RequestParam(defaultValue = "30") int minutes) {
        List<AreaSummaryDTO> summary = sensorDataService.getAllAreasSummary(minutes);
        return Result.success(summary);
    }
}
