package com.healthtracker.service;

import com.healthtracker.dto.MetricRequest;
import com.healthtracker.model.Metric;
import com.healthtracker.repository.MetricRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MetricService {

    private final MetricRepository metricRepository;

    private static final Map<String, String> UNIT_MAP = new HashMap<>();

    static {
        UNIT_MAP.put("steps", "steps");
        UNIT_MAP.put("calories", "kcal");
        UNIT_MAP.put("water", "ml");
        UNIT_MAP.put("sleep", "hours");
        UNIT_MAP.put("weight", "kg");
        UNIT_MAP.put("heartRate", "bpm");
        UNIT_MAP.put("exercise", "minutes");
    }

    public Map<String, Object> getMetrics(String userId, String type, int page, int limit,
                                           String startDate, String endDate) {
        PageRequest pageRequest = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "date"));
        Page<Metric> pageResult;

        if (startDate != null && endDate != null) {
            pageResult = metricRepository.findByUserIdAndTypeAndDateBetween(userId, type, startDate, endDate, pageRequest);
        } else {
            pageResult = metricRepository.findByUserIdAndType(userId, type, pageRequest);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("metrics", pageResult.getContent());
        result.put("total", pageResult.getTotalElements());
        result.put("page", page);
        result.put("totalPages", pageResult.getTotalPages());
        return result;
    }

    public Metric logMetric(String userId, String type, MetricRequest request) {
        String date = request.getDate() != null ? request.getDate()
                : LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        Metric metric = Metric.builder()
                .userId(userId)
                .type(type)
                .value(request.getValue())
                .unit(UNIT_MAP.getOrDefault(type, ""))
                .note(request.getNote())
                .date(date)
                .build();

        return metricRepository.save(metric);
    }

    public Metric updateMetric(String userId, String id, MetricRequest request) {
        Metric metric = metricRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Metric not found"));

        if (!metric.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        if (request.getValue() != null) metric.setValue(request.getValue());
        if (request.getNote() != null) metric.setNote(request.getNote());
        if (request.getDate() != null) metric.setDate(request.getDate());

        return metricRepository.save(metric);
    }

    public void deleteMetric(String userId, String id) {
        Metric metric = metricRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Metric not found"));

        if (!metric.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        metricRepository.deleteById(id);
    }

    public List<Metric> getMetricsByTypeAndDateRange(String userId, String type, String startDate, String endDate) {
        return metricRepository.findByUserIdAndTypeAndDateBetween(userId, type, startDate, endDate);
    }

    public List<Metric> getMetricsByType(String userId, String type) {
        return metricRepository.findByUserIdAndType(userId, type);
    }

    public List<Metric> getMetricsByDate(String userId, String type, String date) {
        return metricRepository.findByUserIdAndTypeAndDate(userId, type, date);
    }

    public List<Metric> getAllMetrics(String userId) {
        return metricRepository.findByUserId(userId);
    }
}
