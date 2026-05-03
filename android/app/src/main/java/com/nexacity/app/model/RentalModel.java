package com.nexacity.app.model;
import java.util.List;
public class RentalModel {
    public long id, ownerId;
    public String title, description, type, rentalPeriod, imageUrl, address, city;
    public double pricePerNight, pricePerMonth, pricePerDay, areaSqm, lat, lng;
    public int rooms, floor, totalFloors, maxGuests;
    public List<String> amenities, imageUrls;
    public float rating;
    public int reviewCount;
    public boolean isAvailable, available;
}