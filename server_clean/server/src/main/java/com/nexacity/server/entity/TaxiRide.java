package com.nexacity.server.entity;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @Entity @Table(name="taxi_rides")
public class TaxiRide {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long userId, driverId;
    public String status, carClass, fromAddress, toAddress;
    public double fromLat, fromLng, toLat, toLng, price;
    public LocalDateTime createdAt = LocalDateTime.now();
}