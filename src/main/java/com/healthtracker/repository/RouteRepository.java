package com.healthtracker.repository;

import com.healthtracker.model.Route;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface RouteRepository extends MongoRepository<Route, String> {
    List<Route> findByUserIdOrderByDateDesc(String userId);
    List<Route> findByUserId(String userId);
}
