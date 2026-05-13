package com.healthtracker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "challenges")
public class Challenge {

    @Id
    private String id;

    private String title;

    private String description;

    private String type; // steps, calories, exercise, water

    private Double target;

    private String unit;

    private Integer duration; // days

    private String icon;

    @Builder.Default
    private List<Participant> participants = new ArrayList<>();

    @Builder.Default
    private Boolean isPublic = true;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Participant {
        private String userId;
        private Double progress;
        private LocalDateTime joinedAt;
    }
}
