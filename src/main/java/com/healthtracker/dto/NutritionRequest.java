package com.healthtracker.dto;

import lombok.Data;

@Data
public class NutritionRequest {
    private String mealName;
    private String mealType;
    private Double calories;
    private Double protein;
    private Double carbs;
    private Double fats;
    private Double fiber;
    private String note;
    private String date;
}
