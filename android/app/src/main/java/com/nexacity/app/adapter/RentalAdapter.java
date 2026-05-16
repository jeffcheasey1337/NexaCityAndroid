package com.nexacity.app.adapter;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.RentalModel;
import java.util.*;
public class RentalAdapter extends ListAdapter<RentalModel, RentalAdapter.VH> {
    public interface OnClick { void onClick(RentalModel r); }
    private final OnClick listener;
    public RentalAdapter(OnClick listener) {
        super(new DiffUtil.ItemCallback<RentalModel>() {
            @Override public boolean areItemsTheSame(@NonNull RentalModel a, @NonNull RentalModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull RentalModel a, @NonNull RentalModel b) { return a.id == b.id; }
        });
        this.listener = listener;
    }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_rental, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        RentalModel m = getItem(pos);
        if (h.tvTitle != null) h.tvTitle.setText(m.title);
        if (h.tvType != null) h.tvType.setText(m.type != null ? m.type : "Apartment");
        if (h.tvAddress != null) h.tvAddress.setText(m.address != null && !m.address.equals("null") && !m.address.isEmpty() ? m.address : m.city != null && !m.city.equals("null") ? m.city : "");
        if (h.tvRooms != null) h.tvRooms.setText(m.rooms + " rooms • " + (int)m.areaSqm + " m²");
        if (h.tvPrice != null) {
            double price = m.pricePerNight > 0 ? m.pricePerNight : m.pricePerMonth;
            String period = m.pricePerNight > 0 ? "/night" : "/month";
            h.tvPrice.setText(String.format("%.0f ₽%s", price, period));
        }
        String imgUrl = (m.imageUrls != null && !m.imageUrls.isEmpty()) ? m.imageUrls.get(0) : m.imageUrl;
        if (h.ivPhoto != null && imgUrl != null)
            Glide.with(h.ivPhoto).load(imgUrl).centerCrop().placeholder(android.R.color.darker_gray).into(h.ivPhoto);
        if (h.btnBook != null) h.btnBook.setOnClickListener(v -> { if (listener != null) listener.onClick(m); });
        h.itemView.setOnClickListener(v -> { if (listener != null) listener.onClick(m); });
    }
    static class VH extends RecyclerView.ViewHolder {
        ImageView ivPhoto; TextView tvTitle, tvType, tvAddress, tvRooms, tvPrice, btnBook;
        VH(View v) { super(v);
            ivPhoto = v.findViewById(R.id.ivRentalPhoto);
            tvTitle = v.findViewById(R.id.tvRentalTitle);
            tvType = v.findViewById(R.id.tvRentalType);
            tvAddress = v.findViewById(R.id.tvRentalAddress);
            tvRooms = v.findViewById(R.id.tvRentalRooms);
            tvPrice = v.findViewById(R.id.tvRentalPrice);
            btnBook = v.findViewById(R.id.btnRentalBook);
        }
    }
}