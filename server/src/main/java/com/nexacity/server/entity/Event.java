package com.nexacity.server.entity;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @Entity @Table(name="events")
public class Event {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String title, description, imageUrl, type, city, address, venue;
    public double price, lat, lng;
    public int capacity, soldTickets;
    public boolean isPublished = true;
    public LocalDateTime eventDate, createdAt = LocalDateTime.now();
}