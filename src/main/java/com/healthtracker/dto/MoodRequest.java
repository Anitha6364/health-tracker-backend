package com.healthtracker.dto;

import lombok.Data;

import java.util.List;

@Data
public class MoodRequest {
    private String emotion;
    private Integer score;
    private Integer energy;
    private String note;
    private List<String> tags;
    private String date;
}
