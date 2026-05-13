package com.healthtracker.service;

import com.healthtracker.model.Metric;
import com.healthtracker.model.Mood;
import com.healthtracker.model.Nutrition;
import com.healthtracker.repository.MetricRepository;
import com.healthtracker.repository.MoodRepository;
import com.healthtracker.repository.NutritionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportService {

    private final MetricRepository metricRepository;
    private final NutritionRepository nutritionRepository;
    private final MoodRepository moodRepository;

    public String exportMetricsCsv(String userId) {
        List<Metric> metrics = metricRepository.findByUserId(userId);
        StringBuilder sb = new StringBuilder();
        sb.append("id,type,value,unit,note,date,createdAt\n");
        for (Metric m : metrics) {
            sb.append(escapeCsv(m.getId())).append(",");
            sb.append(escapeCsv(m.getType())).append(",");
            sb.append(m.getValue()).append(",");
            sb.append(escapeCsv(m.getUnit())).append(",");
            sb.append(escapeCsv(m.getNote())).append(",");
            sb.append(escapeCsv(m.getDate())).append(",");
            sb.append(m.getCreatedAt()).append("\n");
        }
        return sb.toString();
    }

    public String exportNutritionCsv(String userId) {
        List<Nutrition> items = nutritionRepository.findByUserId(userId);
        StringBuilder sb = new StringBuilder();
        sb.append("id,mealName,mealType,calories,protein,carbs,fats,fiber,note,date,createdAt\n");
        for (Nutrition n : items) {
            sb.append(escapeCsv(n.getId())).append(",");
            sb.append(escapeCsv(n.getMealName())).append(",");
            sb.append(escapeCsv(n.getMealType())).append(",");
            sb.append(n.getCalories()).append(",");
            sb.append(n.getProtein()).append(",");
            sb.append(n.getCarbs()).append(",");
            sb.append(n.getFats()).append(",");
            sb.append(n.getFiber()).append(",");
            sb.append(escapeCsv(n.getNote())).append(",");
            sb.append(escapeCsv(n.getDate())).append(",");
            sb.append(n.getCreatedAt()).append("\n");
        }
        return sb.toString();
    }

    public String exportMoodCsv(String userId) {
        List<Mood> moods = moodRepository.findByUserId(userId);
        StringBuilder sb = new StringBuilder();
        sb.append("id,emotion,score,energy,note,tags,date,createdAt\n");
        for (Mood m : moods) {
            sb.append(escapeCsv(m.getId())).append(",");
            sb.append(escapeCsv(m.getEmotion())).append(",");
            sb.append(m.getScore()).append(",");
            sb.append(m.getEnergy()).append(",");
            sb.append(escapeCsv(m.getNote())).append(",");
            String tags = m.getTags() != null ? String.join("|", m.getTags()) : "";
            sb.append(escapeCsv(tags)).append(",");
            sb.append(escapeCsv(m.getDate())).append(",");
            sb.append(m.getCreatedAt()).append("\n");
        }
        return sb.toString();
    }

    public String exportFullCsv(String userId) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== METRICS ===\n");
        sb.append(exportMetricsCsv(userId));
        sb.append("\n=== NUTRITION ===\n");
        sb.append(exportNutritionCsv(userId));
        sb.append("\n=== MOOD ===\n");
        sb.append(exportMoodCsv(userId));
        return sb.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
