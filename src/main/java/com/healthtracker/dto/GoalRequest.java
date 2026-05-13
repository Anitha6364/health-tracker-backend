package com.healthtracker.dto;

import lombok.Data;

@Data
public class GoalRequest {
    private Double target;
    private String unit;
}
