package com.nexacity.app.model;
import java.util.List;
public class CreateOrderRequest {
    public String deliveryAddress, paymentMethod, type;
    public double totalAmount;
    public Long restaurantId;
    public List<OrderItemRequest> items;
}