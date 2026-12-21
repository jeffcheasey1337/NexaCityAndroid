package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.Event;
import com.nexacity.server.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/events") @RequiredArgsConstructor
public class EventController {
    private final EventRepository repo;
    @GetMapping public ResponseEntity<ApiResponse<List<Event>>> list(@RequestParam(required=false) String type, @RequestParam(required=false) String city, @RequestParam(required=false) Integer page) {
        List<Event> items = type != null ? repo.findByTypeAndIsPublishedTrue(type) : repo.findByIsPublishedTrue();
        return ResponseEntity.ok(ApiResponse.ok(items));
    }
    @GetMapping("/{id}") public ResponseEntity<ApiResponse<Event>> get(@PathVariable Long id) {
        return repo.findById(id).map(e -> ResponseEntity.ok(ApiResponse.ok(e))).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/{id}/ticket") public ResponseEntity<ApiResponse<Map<String,Object>>> buyTicket(@PathVariable Long id, @RequestBody Map<String,Object> body) {
        Map<String,Object> ticket = new HashMap<>();
        ticket.put("id", System.currentTimeMillis()); ticket.put("eventId", id);
        ticket.put("qrCode", "QR-" + id + "-" + System.currentTimeMillis());
        ticket.put("status", "CONFIRMED");
        return ResponseEntity.ok(ApiResponse.ok(ticket));
    }
}