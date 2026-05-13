package com.healthtracker.dto;

import lombok.Data;

@Data
public class MetricRequest {
    private Double value;
    private String note;
    private String date;
}
