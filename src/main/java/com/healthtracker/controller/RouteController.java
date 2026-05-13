package com.healthtracker.controller;

import com.healthtracker.model.Route;
import com.healthtracker.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gps")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> listRoutes(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<Map<String, Object>> routes = routeService.listRoutes(userDetails.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", routes);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRoute(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String id) {
        try {
            Route route = routeService.getRoute(userDetails.getUsername(), id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", route);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.status(e.getMessage().equals("Unauthorized") ? 403 : 404).body(error);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> saveRoute(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> request) {
        try {
            Route route = routeService.saveRoute(userDetails.getUsername(), request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", route);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRoute(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String id) {
        try {
            routeService.deleteRoute(userDetails.getUsername(), id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Route deleted successfully");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
