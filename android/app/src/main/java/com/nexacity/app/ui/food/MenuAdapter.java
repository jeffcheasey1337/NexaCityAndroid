package com.nexacity.app.ui.food;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.MenuItemModel;
import java.util.List;
public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.VH> {
    private final List<MenuItemModel> items;
    public MenuAdapter(List<MenuItemModel> items) { this.items = items; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_menu_item, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        MenuItemModel m = items.get(pos);
        if (h.tvName != null) h.tvName.setText(m.name);
        if (h.tvDesc != null) h.tvDesc.setText(m.description);
        if (h.tvPrice != null) h.tvPrice.setText(String.format("%.0f ₽", m.price));
        if (h.tvWeight != null) h.tvWeight.setText(m.weightGrams + "g");
        if (h.ivPhoto != null && m.imageUrl != null)
            Glide.with(h.ivPhoto).load(m.imageUrl).centerCrop().into(h.ivPhoto);
    }
    @Override public int getItemCount() { return items == null ? 0 : items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        ImageView ivPhoto; TextView tvName, tvDesc, tvPrice, tvWeight;
        VH(View v) { super(v);
            ivPhoto = v.findViewById(R.id.ivMenuItemPhoto);
            tvName = v.findViewById(R.id.tvMenuItemName);
            tvDesc = v.findViewById(R.id.tvMenuItemDesc);
            tvPrice = v.findViewById(R.id.tvMenuItemPrice);
            tvWeight = v.findViewById(R.id.tvMenuItemWeight);
        }
    }
}