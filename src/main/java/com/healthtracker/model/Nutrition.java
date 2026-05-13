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
@Document(collection = "nutrition")
public class Nutrition {

    @Id
    private String id;

    @Indexed
    private String userId;

    private String mealName;

    private String mealType; // breakfast, lunch, dinner, snack

    private Double calories;

    private Double protein;

    private Double carbs;

    private Double fats;

    private Double fiber;

    private String note;

    private String date; // yyyy-MM-dd

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
