package com.nexacity.app.ui.food;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import retrofit2.*;
import java.util.List;
public class RestaurantDetailBottomSheet extends BottomSheetDialogFragment {
    private static final String ARG_NAME = "name";
    private static final String ARG_IMAGE = "image";
    private static final String ARG_ID = "id";
    private static final String ARG_CUISINE = "cuisine";
    public static RestaurantDetailBottomSheet newInstance(RestaurantModel r) {
        RestaurantDetailBottomSheet f = new RestaurantDetailBottomSheet();
        Bundle b = new Bundle();
        b.putLong(ARG_ID, r.id);
        b.putString(ARG_NAME, r.name);
        b.putString(ARG_IMAGE, r.imageUrl);
        b.putString(ARG_CUISINE, r.cuisineType);
        f.setArguments(b);
        return f;
    }
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.sheet_restaurant, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        Bundle args = getArguments();
        if (args == null) return;
        TextView tvName = v.findViewById(R.id.tvSheetRestName);
        TextView tvCuisine = v.findViewById(R.id.tvSheetRestCuisine);
        ImageView ivCover = v.findViewById(R.id.ivSheetRestCover);
        RecyclerView rv = v.findViewById(R.id.rvSheetMenu);
        ProgressBar pb = v.findViewById(R.id.pbSheetMenu);
        if (tvName != null) tvName.setText(args.getString(ARG_NAME));
        if (tvCuisine != null) tvCuisine.setText(args.getString(ARG_CUISINE));
        if (ivCover != null && args.getString(ARG_IMAGE) != null)
            Glide.with(this).load(args.getString(ARG_IMAGE)).centerCrop().into(ivCover);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(requireContext()));
            if (pb != null) pb.setVisibility(View.VISIBLE);
            RetrofitClient.api().getMenu(args.getLong(ARG_ID)).enqueue(new Callback<ApiResponse<List<MenuItemModel>>>() {
                @Override public void onResponse(Call<ApiResponse<List<MenuItemModel>>> c, Response<ApiResponse<List<MenuItemModel>>> r) {
                    if (pb != null) pb.setVisibility(View.GONE);
                    if (!isAdded()) return;
                    if (r.isSuccessful() && r.body() != null && r.body().data != null)
                        rv.setAdapter(new MenuAdapter(r.body().data));
                }
                @Override public void onFailure(Call<ApiResponse<List<MenuItemModel>>> c, Throwable t) {
                    if (pb != null) pb.setVisibility(View.GONE);
                }
            });
        }
    }
}