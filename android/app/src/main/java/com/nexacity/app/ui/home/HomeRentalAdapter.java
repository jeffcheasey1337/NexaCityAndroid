package com.nexacity.app.ui.home;
import android.view.*; import android.widget.*;
import androidx.annotation.*; import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R; import com.nexacity.app.model.RentalModel;
import java.util.*;
public class HomeRentalAdapter extends RecyclerView.Adapter<HomeRentalAdapter.VH> {
    private final List<RentalModel> items;
    public HomeRentalAdapter(List<RentalModel> items) { this.items = items; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_home_rental, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        RentalModel m = items.get(pos);
        h.tvName.setText(m.title);
        h.tvPrice.setText(String.format("%.0f ₽/night", m.pricePerDay > 0 ? m.pricePerDay : m.pricePerNight));
        if (m.imageUrl != null) Glide.with(h.iv).load(m.imageUrl).centerCrop().into(h.iv);
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        ImageView iv; TextView tvName, tvPrice;
        VH(View v) { super(v); iv=v.findViewById(R.id.ivHomeRental); tvName=v.findViewById(R.id.tvHomeRentalName); tvPrice=v.findViewById(R.id.tvHomeRentalPrice); }
    }
}