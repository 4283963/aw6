package com.factory.monitor.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AreaSummaryDTO {

    private String area;
    private Double avgTemperature;
    private Double avgHumidity;
    private Long validCount;
    private Long expectedSensorCount;
    private AreaStatus status;
}
