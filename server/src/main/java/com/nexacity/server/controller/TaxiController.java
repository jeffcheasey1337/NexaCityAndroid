package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.TaxiRide;
import com.nexacity.server.repository.TaxiRideRepository;
import com.nexacity.server.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/taxi") @RequiredArgsConstructor
public class TaxiController {
    private final TaxiRideRepository repo;
    private final JwtService jwtService;
    private Long uid(HttpServletRequest req) { return Long.parseLong(jwtService.extractUserId(req.getHeader("Authorization").substring(7))); }
    @PostMapping("/estimate") public ResponseEntity<ApiResponse<Map<String,Object>>> estimate(@RequestBody Map<String,Object> body) {
        Map<String,Object> result = new HashMap<>();
        result.put("economy", Map.of("price", 350, "time", 5, "class", "Economy"));
        result.put("comfort", Map.of("price", 550, "time", 3, "class", "Comfort"));
        result.put("business", Map.of("price", 950, "time", 2, "class", "Business"));
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
    @PostMapping("/book") public ResponseEntity<ApiResponse<TaxiRide>> book(@RequestBody TaxiRide ride, HttpServletRequest req) {
        ride.setUserId(uid(req)); ride.setStatus("SEARCHING");
        return ResponseEntity.ok(ApiResponse.ok(repo.save(ride)));
    }
    @GetMapping("/active") public ResponseEntity<ApiResponse<TaxiRide>> active(HttpServletRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(repo.findFirstByDriverIdAndStatusNot(uid(req), "COMPLETED").orElse(null)));
    }
    @PutMapping("/{id}/status") public ResponseEntity<ApiResponse<Void>> status(@PathVariable Long id, @RequestBody Map<String,String> body) {
        repo.findById(id).ifPresent(r -> { r.setStatus(body.get("status")); repo.save(r); });
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
    @GetMapping("/nearby") public ResponseEntity<ApiResponse<List<Map<String,Object>>>> nearby(@RequestParam double lat, @RequestParam double lng) {
        List<Map<String,Object>> drivers = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Map<String,Object> d = new HashMap<>();
            d.put("id", i+1); d.put("name", "Driver " + (i+1));
            d.put("lat", lat + (Math.random()-0.5)*0.01);
            d.put("lng", lng + (Math.random()-0.5)*0.01);
            d.put("rating", 4.5 + Math.random()*0.5);
            drivers.add(d);
        }
        return ResponseEntity.ok(ApiResponse.ok(drivers));
    }
}