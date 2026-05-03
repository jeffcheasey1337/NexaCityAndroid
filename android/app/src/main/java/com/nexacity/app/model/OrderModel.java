package com.nexacity.app.model;
import java.util.List;
public class OrderModel {
    public long id, userId, addressId, restaurantId;
    public String status, paymentMethod, paymentStatus, type, notes, deliveryAddress;
    public double subtotal, deliveryFee, discount, total, totalAmount;
    public Object createdAt, updatedAt;
    public List<OrderItemModel> items;
    public AddressModel address;
    public UserModel courier;
    public double getTotal() { return total > 0 ? total : totalAmount; }
    public String getAddress() { return deliveryAddress != null ? deliveryAddress : notes != null ? notes : ""; }
}