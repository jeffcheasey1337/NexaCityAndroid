package com.nexacity.app.ui.market;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nexacity.app.R;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.db.entity.CartEntity;
import com.nexacity.app.model.ProductModel;
import com.nexacity.app.utils.SessionManager;
public class ProductDetailBottomSheet extends BottomSheetDialogFragment {
    private static final String ARG_ID = "id";
    private static final String ARG_TITLE = "title";
    private static final String ARG_IMAGE = "image";
    private static final String ARG_PRICE = "price";
    private static final String ARG_OLD = "old";
    private static final String ARG_BRAND = "brand";
    public static ProductDetailBottomSheet newInstance(ProductModel p) {
        ProductDetailBottomSheet f = new ProductDetailBottomSheet();
        Bundle b = new Bundle();
        b.putLong(ARG_ID, p.id);
        b.putString(ARG_TITLE, p.title != null ? p.title : p.name);
        b.putString(ARG_IMAGE, p.imageUrl);
        b.putDouble(ARG_PRICE, p.price);
        b.putDouble(ARG_OLD, p.oldPrice);
        b.putString(ARG_BRAND, p.brand != null ? p.brand : "");
        f.setArguments(b);
        return f;
    }
    @Override public void onStart() {
        super.onStart();
        com.google.android.material.bottomsheet.BottomSheetDialog d = (com.google.android.material.bottomsheet.BottomSheetDialog) getDialog();
        if (d != null) {
            android.view.View bs = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bs != null) bs.setBackgroundColor(com.nexacity.app.utils.ThemeManager.getBgColor(requireContext()));
        }
    }
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.sheet_product, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        Bundle args = getArguments();
        if (args == null) return;
        ImageView ivPhoto = v.findViewById(R.id.ivSheetProductPhoto);
        TextView tvTitle = v.findViewById(R.id.tvSheetProductTitle);
        TextView tvBrand = v.findViewById(R.id.tvSheetProductBrand);
        TextView tvPrice = v.findViewById(R.id.tvSheetProductPrice);
        TextView tvOld = v.findViewById(R.id.tvSheetProductOldPrice);
        TextView tvStatus = v.findViewById(R.id.tvCartStatus);
        TextView btnAdd = v.findViewById(R.id.btnSheetAddToCart);
        TextView btnBuy = v.findViewById(R.id.btnSheetBuyNow);
        if (tvTitle != null) tvTitle.setText(args.getString(ARG_TITLE));
        if (tvBrand != null) tvBrand.setText(args.getString(ARG_BRAND));
        if (tvPrice != null) tvPrice.setText(String.format("%.0f ₽", args.getDouble(ARG_PRICE)));
        double old = args.getDouble(ARG_OLD);
        if (tvOld != null && old > args.getDouble(ARG_PRICE))
            tvOld.setText(String.format("%.0f ₽", old));
        if (ivPhoto != null && args.getString(ARG_IMAGE) != null)
            Glide.with(this).load(args.getString(ARG_IMAGE)).centerCrop().into(ivPhoto);
        if (btnAdd != null) btnAdd.setOnClickListener(btn -> {
            addToCart(args.getLong(ARG_ID), args.getString(ARG_TITLE), args.getDouble(ARG_PRICE));
            if (tvStatus != null) tvStatus.setVisibility(View.VISIBLE);
            btnAdd.setText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.added_to_cart_btn));
            btnAdd.setBackgroundColor(0xFF4CAF50);
        });
        if (btnBuy != null) btnBuy.setOnClickListener(btn -> {
            addToCart(args.getLong(ARG_ID), args.getString(ARG_TITLE), args.getDouble(ARG_PRICE));
            Toast.makeText(requireContext(), com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.proceeding_checkout), Toast.LENGTH_SHORT).show();
            dismiss();
        });
    }
    private void addToCart(long productId, String title, double price) {
        long uid = SessionManager.get(requireContext()).getUserId();
        NexaCityDatabase db = NexaCityDatabase.get(requireContext());
        new Thread(() -> {
            CartEntity existing = db.cartDao().getItem(uid, productId);
            if (existing != null) {
                db.cartDao().setQty(existing.id, existing.quantity + 1);
            } else {
                CartEntity item = new CartEntity();
                item.userId = uid;
                item.productId = productId;
                item.productName = title;
                item.productImage = getArguments() != null ? getArguments().getString(ARG_IMAGE) : null;
                item.price = price;
                item.unitPrice = price;
                item.quantity = 1;
                item.addedAt = System.currentTimeMillis();
                db.cartDao().insert(item);
            }
            if (isAdded()) requireActivity().runOnUiThread(() ->
                Toast.makeText(requireContext(), com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.added_to_cart), Toast.LENGTH_SHORT).show());
        }).start();
    }
}