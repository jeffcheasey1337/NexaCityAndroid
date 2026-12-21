package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.Order;
import com.nexacity.server.repository.OrderRepository;
import com.nexacity.server.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/driver") @RequiredArgsConstructor
public class DriverController {
    private final OrderRepository orderRepo;
    private final JwtService jwtService;
    @PutMapping("/location") public ResponseEntity<Void> location(@RequestBody Object body) { return ResponseEntity.ok().build(); }
    @GetMapping("/orders") public ResponseEntity<ApiResponse<List<Order>>> orders(@RequestParam(required=false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(orderRepo.findByStatusOrderByCreatedAtDesc(status != null ? status.split(",")[0] : "PENDING")));
    }
    @PutMapping("/orders/{id}/status") public ResponseEntity<ApiResponse<Void>> orderStatus(@PathVariable Long id, @RequestParam String status) {
        orderRepo.findById(id).ifPresent(o -> { o.setStatus(status); orderRepo.save(o); });
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
    @PutMapping("/duty") public ResponseEntity<ApiResponse<Void>> duty(@RequestParam boolean active) { return ResponseEntity.ok(ApiResponse.ok(null)); }
    @GetMapping("/stats") public ResponseEntity<ApiResponse<Map<String,Object>>> stats(@RequestParam(required=false) String period) {
        Map<String,Object> s = new HashMap<>();
        s.put("totalRides", 42); s.put("totalEarnings", 15600); s.put("rating", 4.8); s.put("completionRate", 97);
        return ResponseEntity.ok(ApiResponse.ok(s));
    }
}