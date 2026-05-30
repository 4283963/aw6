package com.factory.monitor.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "area_config",
        uniqueConstraints = @UniqueConstraint(columnNames = "area_name"))
public class AreaConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "area_name", nullable = false, unique = true)
    private String areaName;

    @Column(name = "temp_threshold")
    private Double tempThreshold;

    @Column(name = "humidity_threshold")
    private Double humidityThreshold;

    @Column(name = "duty_email")
    private String dutyEmail;

    @Column(name = "duty_person")
    private String dutyPerson;
}
