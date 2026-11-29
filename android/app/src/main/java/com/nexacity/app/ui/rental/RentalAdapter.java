package com.nexacity.app.ui.rental;

import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.RentalModel;
import java.util.List;

public class RentalAdapter extends RecyclerView.Adapter<RentalAdapter.VH> {
    public interface OnClick { void onClick(RentalModel r); }
    private final List<RentalModel> items;
    private final OnClick onClick;
    private int lastPosition = -1;

    public RentalAdapter(List<RentalModel> items, OnClick onClick) {
        this.items = items; this.onClick = onClick;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_rental, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        RentalModel r = items.get(pos);

        if (h.tvTitle   != null) h.tvTitle.setText(r.title != null ? r.title : "");
        if (h.tvType    != null) h.tvType.setText(r.type != null ? r.type : "");

        String addr = (r.address != null && !r.address.equals("null") && !r.address.trim().isEmpty())
                    ? r.address
                    : (r.city != null && !r.city.equals("null") && !r.city.trim().isEmpty())
                    ? r.city : "";
        if (h.tvAddress != null) h.tvAddress.setText(addr);

        if (h.tvRating  != null) h.tvRating.setText(r.rating > 0 ? String.format("%.1f", r.rating) : "");
        if (h.tvRooms   != null) h.tvRooms.setText(r.rooms > 0 ? "\uD83D\uDECF " + r.rooms + " rooms \u2022 " + (int)r.areaSqm + " m\u00B2" : "");

        double price = r.pricePerNight > 0 ? r.pricePerNight
                     : r.pricePerDay   > 0 ? r.pricePerDay
                     : r.pricePerMonth;
        String period = r.pricePerNight > 0 ? "/night" : r.pricePerDay > 0 ? "/day" : "/month";
        if (h.tvPrice   != null) h.tvPrice.setText(price > 0 ? String.format("%.0f \u20BD%s", price, period) : "");

        String img = r.imageUrl;
        if ((img == null || img.isEmpty()) && r.imageUrls != null && !r.imageUrls.isEmpty())
            img = r.imageUrls.get(0);
        if (img != null && !img.isEmpty() && h.ivPhoto != null) {
            String url = img.startsWith("http") ? img : "http://10.0.2.2:8080/img/" + img;
            Glide.with(h.ivPhoto).load(url).centerCrop()
                .placeholder(R.drawable.ic_home).into(h.ivPhoto);
        }

        h.itemView.setOnClickListener(v -> {
            h.itemView.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80)
                .withEndAction(() -> h.itemView.animate().scaleX(1f).scaleY(1f)
                    .setDuration(120).setInterpolator(new OvershootInterpolator(1.5f)).start()).start();
            onClick.onClick(r);
        });
        if (h.btnBook != null) h.btnBook.setOnClickListener(v -> onClick.onClick(r));

        if (pos > lastPosition) {
            h.itemView.setAlpha(0f); h.itemView.setTranslationY(25f);
            h.itemView.animate().alpha(1f).translationY(0f)
                .setDuration(350).setStartDelay(pos * 60L)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
            lastPosition = pos;
        }
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvTitle, tvAddress, tvPrice, tvRating, tvType, tvRooms, tvWifi, btnBook;
        VH(@NonNull View v) {
            super(v);
            ivPhoto    = v.findViewById(R.id.ivRentalPhoto);
            tvTitle    = v.findViewById(R.id.tvRentalTitle);
            tvAddress  = v.findViewById(R.id.tvRentalAddress);
            tvPrice    = v.findViewById(R.id.tvRentalPrice);
            tvRating   = v.findViewById(R.id.tvRentalRating);
            tvType     = v.findViewById(R.id.tvRentalType);
            tvRooms    = v.findViewById(R.id.tvRentalRooms);
            tvWifi     = v.findViewById(R.id.tvRentalRooms); // same view, reuse
            btnBook    = v.findViewById(R.id.btnRentalBook);
        }
    }
}