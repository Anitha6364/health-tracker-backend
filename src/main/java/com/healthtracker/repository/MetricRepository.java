package com.healthtracker.repository;

import com.healthtracker.model.Metric;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MetricRepository extends MongoRepository<Metric, String> {
    Page<Metric> findByUserIdAndType(String userId, String type, Pageable pageable);
    List<Metric> findByUserIdAndType(String userId, String type);
    List<Metric> findByUserIdAndTypeAndDateBetween(String userId, String type, String startDate, String endDate);
    List<Metric> findByUserIdAndTypeAndDate(String userId, String type, String date);
    List<Metric> findByUserIdAndDateBetween(String userId, String startDate, String endDate);
    Page<Metric> findByUserIdAndTypeAndDateBetween(String userId, String type, String startDate, String endDate, Pageable pageable);
    List<Metric> findByUserId(String userId);
}
