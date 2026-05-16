package com.nexacity.app.ui.home;

import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.RestaurantModel;
import java.util.List;

public class HomeRestaurantAdapter extends RecyclerView.Adapter<HomeRestaurantAdapter.VH> {
    public interface OnClick { void onClick(RestaurantModel r); }
    private final List<RestaurantModel> items;
    private final OnClick onClick;
    private int lastPos = -1;

    public HomeRestaurantAdapter(List<RestaurantModel> items, OnClick onClick) {
        this.items = items;
        this.onClick = onClick;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_home_restaurant, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        RestaurantModel r = items.get(pos);
        h.tvName.setText(r.name != null ? r.name : "");
        h.tvRating.setText(r.rating > 0 ? String.format("%.1f", r.rating) : "");
        h.tvTime.setText(r.deliveryTimeMax > 0 ? r.deliveryTimeMax + " \u043c\u0438\u043d" : "");

        if (r.imageUrl != null && !r.imageUrl.isEmpty()) {
            String url = r.imageUrl.startsWith("http") ? r.imageUrl
                : "http://10.0.2.2:8080/img/" + r.imageUrl;
            Glide.with(h.itemView).load(url).centerCrop()
                .placeholder(R.drawable.ic_food).into(h.ivImage);
        }

        h.itemView.setOnClickListener(v -> {
            h.itemView.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80)
                .withEndAction(() -> h.itemView.animate().scaleX(1f).scaleY(1f)
                    .setDuration(120).setInterpolator(new OvershootInterpolator(1.5f)).start()).start();
            onClick.onClick(r);
        });

        if (pos > lastPos) {
            h.itemView.setAlpha(0f);
            h.itemView.setTranslationY(20f);
            h.itemView.animate().alpha(1f).translationY(0f)
                .setDuration(300).setStartDelay(pos * 50L)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
            lastPos = pos;
        }
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvRating, tvTime;
        VH(@NonNull View v) {
            super(v);
            ivImage  = v.findViewById(R.id.ivHomeRestImage);
            tvName   = v.findViewById(R.id.tvHomeRestName);
            tvRating = v.findViewById(R.id.tvHomeRestRating);
            tvTime   = v.findViewById(R.id.tvHomeRestTime);
        }
    }
}