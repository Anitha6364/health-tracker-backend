package com.healthtracker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "goals")
@CompoundIndex(name = "userId_type_unique", def = "{'userId': 1, 'type': 1}", unique = true)
public class Goal {

    @Id
    private String id;

    private String userId;

    private String type; // steps, calories, water, sleep, weight, heartRate, exercise

    private Double target;

    private String unit;
}
