package com.healthtracker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "metrics")
public class Metric {

    @Id
    private String id;

    @Indexed
    private String userId;

    private String type; // steps, calories, water, sleep, weight, heartRate, exercise

    private Double value;

    private String unit;

    private String note;

    private String date; // yyyy-MM-dd

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
