package com.nexacity.app.ui.home;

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

public class HomeRentalAdapter extends RecyclerView.Adapter<HomeRentalAdapter.VH> {
    public interface OnClick { void onClick(RentalModel r); }
    private final List<RentalModel> items;
    private final OnClick onClick;
    private int lastPos = -1;

    public HomeRentalAdapter(List<RentalModel> items, OnClick onClick) {
        this.items = items; this.onClick = onClick;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_home_rental, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        RentalModel r = items.get(pos);
        h.tvTitle.setText(r.title != null ? r.title : "");
        h.tvType.setText(r.type != null ? r.type : "");
        double price = r.pricePerNight > 0 ? r.pricePerNight : r.pricePerDay > 0 ? r.pricePerDay : r.pricePerMonth;
        h.tvPrice.setText(price > 0 ? String.format("%.0f \u20BD/\u043d\u043e\u0447\u044c", price) : "");

        if (r.imageUrl != null && !r.imageUrl.isEmpty()) {
            String url = r.imageUrl.startsWith("http") ? r.imageUrl : "http://10.0.2.2:8080/img/" + r.imageUrl;
            Glide.with(h.itemView).load(url).centerCrop().placeholder(R.drawable.ic_home).into(h.ivImage);
        }

        h.itemView.setOnClickListener(v -> {
            h.itemView.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80)
                .withEndAction(() -> h.itemView.animate().scaleX(1f).scaleY(1f)
                    .setDuration(120).setInterpolator(new OvershootInterpolator(1.5f)).start()).start();
            onClick.onClick(r);
        });

        if (pos > lastPos) {
            h.itemView.setAlpha(0f); h.itemView.setTranslationY(20f);
            h.itemView.animate().alpha(1f).translationY(0f)
                .setDuration(300).setStartDelay(pos * 50L)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
            lastPos = pos;
        }
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivImage; TextView tvTitle, tvPrice, tvType;
        VH(@NonNull View v) {
            super(v);
            ivImage = v.findViewById(R.id.ivHomeRentalImage);
            tvTitle = v.findViewById(R.id.tvHomeRentalTitle);
            tvPrice = v.findViewById(R.id.tvHomeRentalPrice);
            tvType  = v.findViewById(R.id.tvHomeRentalType);
        }
    }
}