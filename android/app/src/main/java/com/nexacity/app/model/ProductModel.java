package com.nexacity.app.model;
import java.util.List;
public class ProductModel {
    public long id, categoryId;
    public String name, title, description, imageUrl, unit, brand;
    public double price, discountPrice, oldPrice;
    public int stock;
    public float rating;
    public boolean isActive, isFavorite;
    public long createdAt;
    public List<String> images, imageUrls;
    public Object category; // может быть String или CategoryModel
}