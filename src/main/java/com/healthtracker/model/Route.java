package com.healthtracker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "routes")
public class Route {

    @Id
    private String id;

    @Indexed
    private String userId;

    private String name;

    private String activityType; // run, walk, cycle, hike

    private List<Coordinate> coordinates;

    private Double distance;

    private Integer duration; // in seconds

    private Double avgPace;

    private Double avgSpeed;

    private Double calories;

    private Double elevationGain;

    private String date; // yyyy-MM-dd

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Coordinate {
        private Double lat;
        private Double lng;
        private Long timestamp;
    }
}
