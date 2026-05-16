package com.nexacity.app.ui.home;

import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.ProductModel;
import java.util.List;

public class HomeProductAdapter extends RecyclerView.Adapter<HomeProductAdapter.VH> {
    public interface OnClick { void onClick(ProductModel p); }
    private final List<ProductModel> items;
    private final OnClick onClick;
    private int lastPos = -1;

    public HomeProductAdapter(List<ProductModel> items, OnClick onClick) {
        this.items = items;
        this.onClick = onClick;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_home_product, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        ProductModel p = items.get(pos);
        h.tvName.setText(p.name != null ? p.name : "");
        h.tvPrice.setText(p.price > 0 ? String.format("%.0f \u20BD", p.price) : "");

        if (p.imageUrl != null && !p.imageUrl.isEmpty()) {
            String url = p.imageUrl.startsWith("http") ? p.imageUrl
                : "http://10.0.2.2:8080/img/" + p.imageUrl;
            Glide.with(h.itemView).load(url).centerCrop()
                .placeholder(R.drawable.ic_product_placeholder).into(h.ivImage);
        }

        h.itemView.setOnClickListener(v -> {
            h.itemView.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80)
                .withEndAction(() -> h.itemView.animate().scaleX(1f).scaleY(1f)
                    .setDuration(120).setInterpolator(new OvershootInterpolator(2f)).start()).start();
            onClick.onClick(p);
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
        TextView tvName, tvPrice;
        VH(@NonNull View v) {
            super(v);
            ivImage = v.findViewById(R.id.ivHomeProduct);
            tvName  = v.findViewById(R.id.tvHomeProductName);
            tvPrice = v.findViewById(R.id.tvHomeProductPrice);
        }
    }
}