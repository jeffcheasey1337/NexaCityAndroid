package com.nexacity.server.entity;
import jakarta.persistence.*;
import lombok.Data;
@Data @Entity @Table(name="order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long orderId, productId;
    public String productTitle, productImageUrl;
    public double price;
    public int quantity;
    public double subtotal;
}