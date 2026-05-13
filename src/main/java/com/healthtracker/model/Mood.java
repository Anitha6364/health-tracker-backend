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
@Document(collection = "moods")
public class Mood {

    @Id
    private String id;

    @Indexed
    private String userId;

    private String emotion; // great, good, okay, bad, terrible

    private Integer score; // 1-10

    private Integer energy; // 1-10

    private String note;

    private List<String> tags;

    private String date; // yyyy-MM-dd

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
