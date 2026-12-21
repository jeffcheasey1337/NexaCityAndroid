package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/admin") @RequiredArgsConstructor
public class AdminController {
    private final UserRepository userRepo;
    private final OrderRepository orderRepo;
    @GetMapping("/stats") public ResponseEntity<ApiResponse<Map<String,Object>>> stats() {
        Map<String,Object> s = new HashMap<>();
        s.put("totalUsers", userRepo.count()); s.put("totalOrders", orderRepo.count());
        s.put("totalRevenue", 1250000); s.put("activeUsers", userRepo.count());
        return ResponseEntity.ok(ApiResponse.ok(s));
    }
    @GetMapping("/orders") public ResponseEntity<ApiResponse<List<Order>>> orders(@RequestParam(required=false) String status, @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int size) {
        List<Order> items = status != null ? orderRepo.findByStatusOrderByCreatedAtDesc(status) : orderRepo.findAll();
        return ResponseEntity.ok(ApiResponse.ok(items));
    }
    @GetMapping("/users") public ResponseEntity<ApiResponse<List<User>>> users(@RequestParam(required=false) String q, @RequestParam(required=false) String role, @RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(userRepo.findAll()));
    }
    @PutMapping("/users/{id}/ban") public ResponseEntity<ApiResponse<Void>> ban(@PathVariable Long id) {
        userRepo.findById(id).ifPresent(u -> { u.setBanned(!u.isBanned()); userRepo.save(u); });
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
    @PutMapping("/orders/{id}/status") public ResponseEntity<ApiResponse<Void>> orderStatus(@PathVariable Long id, @RequestParam String status) {
        orderRepo.findById(id).ifPresent(o -> { o.setStatus(status); orderRepo.save(o); });
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
    @GetMapping("/disputes") public ResponseEntity<ApiResponse<List<Object>>> disputes() {
        return ResponseEntity.ok(ApiResponse.ok(new ArrayList<>()));
    }
    @PutMapping("/users/{id}/verify-seller") public ResponseEntity<ApiResponse<Void>> verifySeller(@PathVariable Long id) {
        userRepo.findById(id).ifPresent(u -> { u.setRole(User.Role.SELLER); userRepo.save(u); });
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}