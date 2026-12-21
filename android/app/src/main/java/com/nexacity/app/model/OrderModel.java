package com.nexacity.app.model;
import java.text.SimpleDateFormat;
import java.util.*;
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

    /** Время создания заказа в мс (сервер отдаёт LocalDateTime в UTC), 0 если неизвестно. */
    public long getCreatedMillis() {
        if (createdAt == null) return 0;
        try {
            String s = String.valueOf(createdAt);
            if (s.length() < 19) return 0;
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            f.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date d = f.parse(s.substring(0, 19));
            return d != null ? d.getTime() : 0;
        } catch (Exception e) { return 0; }
    }

    /** "Заказ от 21 декабря 2026, 15:48" / "Order from Dec 21, 2026, 15:48" (по языку приложения) */
    public String getTitle() {
        long t = getCreatedMillis();
        if (t == 0) return com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.order_no, id);
        java.util.Locale loc = new java.util.Locale(com.nexacity.app.utils.LocaleManager.get(com.nexacity.app.NexaCityApp.get()));
        SimpleDateFormat f = new SimpleDateFormat(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.date_pattern), loc);
        return com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.order_from, f.format(new Date(t)));
    }

    public int getItemsCount() {
        int n = 0;
        if (items != null) for (OrderItemModel i : items) n += Math.max(1, i.quantity);
        return n;
    }

    public static String pluralItems(int n) {
        return com.nexacity.app.NexaCityApp.get().getResources().getQuantityString(com.nexacity.app.R.plurals.items_count, n, n);
    }
}
