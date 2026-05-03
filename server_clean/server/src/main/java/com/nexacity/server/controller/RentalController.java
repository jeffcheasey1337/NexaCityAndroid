package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.Rental;
import com.nexacity.server.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/rentals") @RequiredArgsConstructor
public class RentalController {
    private final RentalRepository repo;
    @GetMapping public ResponseEntity<ApiResponse<List<Rental>>> list(@RequestParam(required=false) String type, @RequestParam(required=false) String period, @RequestParam(required=false) Double minPrice, @RequestParam(required=false) Double maxPrice, @RequestParam(defaultValue="1") int page) {
        List<Rental> items = type != null ? repo.findByTypeAndIsAvailableTrue(type) : repo.findByIsAvailableTrue();
        return ResponseEntity.ok(ApiResponse.ok(items));
    }
    @GetMapping("/{id}") public ResponseEntity<ApiResponse<Rental>> get(@PathVariable Long id) {
        return repo.findById(id).map(r -> ResponseEntity.ok(ApiResponse.ok(r))).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping public ResponseEntity<ApiResponse<Rental>> create(@RequestBody Rental r) { return ResponseEntity.ok(ApiResponse.ok(repo.save(r))); }
    @PostMapping("/{id}/book") public ResponseEntity<ApiResponse<Map<String,Object>>> book(@PathVariable Long id, @RequestBody Map<String,Object> body) {
        Map<String,Object> booking = new HashMap<>();
        booking.put("id", System.currentTimeMillis()); booking.put("rentalId", id); booking.put("status", "CONFIRMED");
        return ResponseEntity.ok(ApiResponse.ok(booking));
    }
}