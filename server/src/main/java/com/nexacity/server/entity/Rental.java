package com.nexacity.server.entity;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @Entity @Table(name="rentals")
public class Rental {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String title, description, imageUrl, type, address;
    public double pricePerDay, lat, lng;
    public int rooms, maxGuests;
    public boolean isAvailable = true;
    public LocalDateTime createdAt = LocalDateTime.now();
}