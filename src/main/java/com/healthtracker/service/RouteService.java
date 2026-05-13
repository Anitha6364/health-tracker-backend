package com.healthtracker.service;

import com.healthtracker.model.Route;
import com.healthtracker.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;

    public List<Map<String, Object>> listRoutes(String userId) {
        List<Route> routes = routeRepository.findByUserIdOrderByDateDesc(userId);
        // Exclude coordinates for listing
        return routes.stream().map(r -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", r.getId());
            map.put("userId", r.getUserId());
            map.put("name", r.getName());
            map.put("activityType", r.getActivityType());
            map.put("distance", r.getDistance());
            map.put("duration", r.getDuration());
            map.put("avgPace", r.getAvgPace());
            map.put("avgSpeed", r.getAvgSpeed());
            map.put("calories", r.getCalories());
            map.put("elevationGain", r.getElevationGain());
            map.put("date", r.getDate());
            map.put("createdAt", r.getCreatedAt());
            map.put("coordinateCount", r.getCoordinates() != null ? r.getCoordinates().size() : 0);
            return map;
        }).collect(Collectors.toList());
    }

    public Route getRoute(String userId, String id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route not found"));

        if (!route.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        return route;
    }

    public Route saveRoute(String userId, Map<String, Object> request) {
        String date = request.containsKey("date") && request.get("date") != null
                ? request.get("date").toString()
                : LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        List<Route.Coordinate> coordinates = new java.util.ArrayList<>();
        if (request.containsKey("coordinates") && request.get("coordinates") instanceof List) {
            List<?> rawCoords = (List<?>) request.get("coordinates");
            for (Object obj : rawCoords) {
                if (obj instanceof Map) {
                    Map<?, ?> c = (Map<?, ?>) obj;
                    Route.Coordinate coord = new Route.Coordinate();
                    if (c.get("lat") instanceof Number) coord.setLat(((Number) c.get("lat")).doubleValue());
                    if (c.get("lng") instanceof Number) coord.setLng(((Number) c.get("lng")).doubleValue());
                    if (c.get("timestamp") instanceof Number) coord.setTimestamp(((Number) c.get("timestamp")).longValue());
                    coordinates.add(coord);
                }
            }
        }

        Route route = Route.builder()
                .userId(userId)
                .name(getStr(request, "name"))
                .activityType(getStr(request, "activityType"))
                .coordinates(coordinates)
                .distance(getDouble(request, "distance"))
                .duration(request.containsKey("duration") && request.get("duration") instanceof Number
                        ? ((Number) request.get("duration")).intValue() : null)
                .avgPace(getDouble(request, "avgPace"))
                .avgSpeed(getDouble(request, "avgSpeed"))
                .calories(getDouble(request, "calories"))
                .elevationGain(getDouble(request, "elevationGain"))
                .date(date)
                .build();

        return routeRepository.save(route);
    }

    public void deleteRoute(String userId, String id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route not found"));

        if (!route.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        routeRepository.deleteById(id);
    }

    private String getStr(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }

    private Double getDouble(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val instanceof Number) return ((Number) val).doubleValue();
        return null;
    }
}
