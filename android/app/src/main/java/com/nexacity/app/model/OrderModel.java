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

    /** "Заказ от 21 декабря 2026, 15:48" */
    public String getTitle() {
        long t = getCreatedMillis();
        if (t == 0) return "Заказ №" + id;
        SimpleDateFormat f = new SimpleDateFormat("d MMMM yyyy, HH:mm", new Locale("ru"));
        return "Заказ от " + f.format(new Date(t));
    }

    public int getItemsCount() {
        int n = 0;
        if (items != null) for (OrderItemModel i : items) n += Math.max(1, i.quantity);
        return n;
    }

    public static String pluralItems(int n) {
        int m10 = n % 10, m100 = n % 100;
        String w = (m10 == 1 && m100 != 11) ? "товар"
                : (m10 >= 2 && m10 <= 4 && (m100 < 12 || m100 > 14)) ? "товара" : "товаров";
        return n + " " + w;
    }
}
