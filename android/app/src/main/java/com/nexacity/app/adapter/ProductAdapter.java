package com.nexacity.app.adapter;

import android.graphics.Paint;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.ProductModel;
import java.util.List;

public class ProductAdapter extends ListAdapter<ProductModel, ProductAdapter.VH> {

    public interface OnClick { void onClick(ProductModel p); }
    public interface OnCart  { void onCart(ProductModel p); }

    private final OnClick onClick;
    private final OnCart  onCart;
    private int lastPos = -1;

    public ProductAdapter(OnClick onClick, OnCart onCart) {
        super(new DiffUtil.ItemCallback<ProductModel>() {
            @Override public boolean areItemsTheSame(@NonNull ProductModel a, @NonNull ProductModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull ProductModel a, @NonNull ProductModel b) { return a.price == b.price; }
        });
        this.onClick = onClick;
        this.onCart  = onCart;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_product, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        ProductModel p = getItem(pos);

        // Название — name или title
        String name = p.name != null ? p.name : (p.title != null ? p.title : "");
        h.tvTitle.setText(name);

        // Категория / бренд
        String cat = p.brand != null ? p.brand : "";
        if (p.category instanceof String) cat = (String) p.category;
        if (h.tvCategory != null) h.tvCategory.setText(cat);

        // Цена
        h.tvPrice.setText(String.format("%.0f \u20BD", p.price));

        // Рейтинг
        if (h.tvRating != null)
            h.tvRating.setText(p.rating > 0 ? String.format("%.1f", p.rating) : "4.8");

        // Старая цена + скидка
        double oldPrice = p.oldPrice > 0 ? p.oldPrice : p.discountPrice > 0 && p.discountPrice < p.price ? p.price : 0;
        if (oldPrice > 0 && oldPrice > p.price) {
            h.tvOldPrice.setVisibility(View.VISIBLE);
            h.tvOldPrice.setText(String.format("%.0f \u20BD", oldPrice));
            h.tvOldPrice.setPaintFlags(h.tvOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            if (h.tvDiscount != null) {
                int pct = (int)(100 - (p.price / oldPrice * 100));
                h.tvDiscount.setText("-" + pct + "%");
                h.tvDiscount.setVisibility(View.VISIBLE);
            }
        } else {
            h.tvOldPrice.setVisibility(View.GONE);
            if (h.tvDiscount != null) h.tvDiscount.setVisibility(View.GONE);
        }

        // Картинка — imageUrl или imageUrls[0]
        String img = p.imageUrl;
        if ((img == null || img.isEmpty()) && p.imageUrls != null && !p.imageUrls.isEmpty())
            img = p.imageUrls.get(0);
        if (img != null && !img.isEmpty()) {
            String url = img.startsWith("http") ? img : "http://10.0.2.2:8080/img/" + img;
            Glide.with(h.ivImage).load(url).centerCrop()
                .placeholder(R.drawable.ic_product_placeholder).into(h.ivImage);
        }

        h.itemView.setOnClickListener(v -> {
            animatePress(h.itemView);
            onClick.onClick(p);
        });
        h.btnAddToCart.setOnClickListener(v -> {
            animateCart(h.btnAddToCart);
            onCart.onCart(p);
        });

        // Stagger entrance
        if (pos > lastPos) {
            h.itemView.setAlpha(0f);
            h.itemView.setTranslationY(30f);
            h.itemView.animate().alpha(1f).translationY(0f)
                .setDuration(350).setStartDelay(pos % 4 * 50L)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
            lastPos = pos;
        }
    }

    private void animatePress(View v) {
        v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80)
            .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(120)
                .setInterpolator(new OvershootInterpolator(2f)).start()).start();
    }

    private void animateCart(View v) {
        v.animate().scaleX(0.7f).scaleY(0.7f).setDuration(100)
            .withEndAction(() -> v.animate().scaleX(1.2f).scaleY(1.2f).setDuration(150)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(100)
                    .setInterpolator(new OvershootInterpolator(3f)).start()).start()).start();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle, tvPrice, tvOldPrice, tvRating, tvDiscount, tvCategory;
        ImageButton btnAddToCart;

        VH(View v) {
            super(v);
            ivImage      = v.findViewById(R.id.ivProductImage);
            tvTitle      = v.findViewById(R.id.tvProductTitle);
            tvPrice      = v.findViewById(R.id.tvProductPrice);
            tvOldPrice   = v.findViewById(R.id.tvProductOldPrice);
            tvRating     = v.findViewById(R.id.tvProductRating);
            tvDiscount   = v.findViewById(R.id.tvProductDiscount);
            tvCategory   = v.findViewById(R.id.tvCategory);
            btnAddToCart = v.findViewById(R.id.btnAddToCart);
        }
    }
}