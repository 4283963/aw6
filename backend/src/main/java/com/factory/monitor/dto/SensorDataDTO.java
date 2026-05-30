package com.factory.monitor.dto;

import lombok.Data;

@Data
public class SensorDataDTO {

    private String sensorId;
    private String sensorName;
    private String zone;
    private Double temperature;
    private Double humidity;
    private Long timestamp;
}
