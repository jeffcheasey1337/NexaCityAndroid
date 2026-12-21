package com.nexacity.server.controller;
import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.*;
import com.nexacity.server.repository.*;
import com.nexacity.server.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1/orders") @RequiredArgsConstructor
public class OrderController {
    private final OrderRepository repo;
    private final OrderItemRepository itemRepo;
    private final ProductRepository productRepo;
    private final JwtService jwtService;
    private Long uid(HttpServletRequest req) {
        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) return 0L;
        return Long.parseLong(jwtService.extractUserId(auth.substring(7)));
    }
    private Order withItems(Order o) {
        o.setItems(itemRepo.findByOrderId(o.getId()));
        return o;
    }
    @GetMapping("/my") public ResponseEntity<ApiResponse<List<Order>>> my(HttpServletRequest req) {
        List<Order> orders = repo.findByUserIdOrderByCreatedAtDesc(uid(req));
        orders.forEach(this::withItems);
        return ResponseEntity.ok(ApiResponse.ok(orders));
    }
    @PostMapping public ResponseEntity<ApiResponse<Order>> create(@RequestBody Map<String,Object> body, HttpServletRequest req) {
        Order order = new Order();
        order.setUserId(uid(req));
        order.setStatus("PENDING");
        order.setDeliveryAddress((String) body.getOrDefault("deliveryAddress", ""));
        order.setPaymentMethod((String) body.getOrDefault("paymentMethod", "Cash"));
        order.setType((String) body.getOrDefault("type", "DELIVERY"));
        order.setNotes((String) body.getOrDefault("notes", ""));
        double total = body.containsKey("totalAmount") ? ((Number)body.get("totalAmount")).doubleValue() : 0.0;
        order.setTotalAmount(total);
        Order saved = repo.save(order);
        // Сохранить items если есть
        if (body.containsKey("items") && body.get("items") instanceof List) {
            List<Map<String,Object>> items = (List<Map<String,Object>>) body.get("items");
            for (Map<String,Object> item : items) {
                OrderItem oi = new OrderItem();
                oi.setOrderId(saved.getId());
                oi.setProductId(item.containsKey("productId") ? ((Number)item.get("productId")).longValue() : 0L);
                oi.setProductTitle((String) item.getOrDefault("productTitle", "Product"));
                oi.setProductImageUrl((String) item.getOrDefault("productImageUrl", ""));
                oi.setPrice(item.containsKey("price") ? ((Number)item.get("price")).doubleValue() : 0.0);
                oi.setQuantity(item.containsKey("quantity") ? ((Number)item.get("quantity")).intValue() : 1);
                oi.setSubtotal(oi.getPrice() * oi.getQuantity());
                itemRepo.save(oi);
            }
        }
        return ResponseEntity.ok(ApiResponse.ok(withItems(saved)));
    }
    @GetMapping("/{id}") public ResponseEntity<ApiResponse<Order>> get(@PathVariable Long id) {
        return repo.findById(id).map(o -> ResponseEntity.ok(ApiResponse.ok(withItems(o))))
            .orElse(ResponseEntity.notFound().build());
    }
    @PutMapping("/{id}/status") public ResponseEntity<ApiResponse<Order>> status(@PathVariable Long id, @RequestParam String status) {
        return repo.findById(id).map(o -> { o.setStatus(status); return ResponseEntity.ok(ApiResponse.ok(withItems(repo.save(o)))); })
            .orElse(ResponseEntity.notFound().build());
    }
}