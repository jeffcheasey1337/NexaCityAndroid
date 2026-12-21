package com.nexacity.app.ui.home;

import android.os.Bundle;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.ApiResponse;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.SessionManager;
import com.nexacity.app.utils.ThemeManager;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private RecyclerView rvProducts, rvRestaurants, rvRentals;
    private View homeHeader, homeSearchBar, quickActionsRow, promoBanner;
    private View sectionProducts, sectionRestaurants, sectionRentals;
    private TextView tvGreeting, tvUserName;
    private ImageButton btnSearch, btnNotifications, btnMenu;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.fragment_home, c, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        setupGreeting();
        setupListeners();
        setupRecyclerViews();
        startEntranceAnimations();
        loadData();
    }

    private void bindViews(View v) {
        rvProducts         = v.findViewById(R.id.rvFeaturedProducts);
        rvRestaurants      = v.findViewById(R.id.rvRestaurants);
        rvRentals          = v.findViewById(R.id.rvPopularRentals);
        homeHeader         = v.findViewById(R.id.homeHeader);
        homeSearchBar      = v.findViewById(R.id.homeSearchBar);
        quickActionsRow    = v.findViewById(R.id.quickActionsRow);
        promoBanner        = v.findViewById(R.id.promoBanner);
        sectionProducts    = v.findViewById(R.id.sectionProducts);
        sectionRestaurants = v.findViewById(R.id.sectionRestaurants);
        sectionRentals     = v.findViewById(R.id.sectionRentals);
        tvGreeting         = v.findViewById(R.id.tvGreeting);
        tvUserName         = v.findViewById(R.id.tvUserName);
        btnSearch          = v.findViewById(R.id.btnSearch);
        btnNotifications   = v.findViewById(R.id.btnNotifications);
        btnMenu            = v.findViewById(R.id.btnMenu);
    }

    private void setupGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting = hour < 12 ? getString(R.string.good_morning)
                        : hour < 18 ? getString(R.string.good_afternoon)
                        : getString(R.string.good_evening);
        if (tvGreeting != null) tvGreeting.setText(greeting);
        String name = SessionManager.get(requireContext()).getUserName();
        if (tvUserName != null)
            tvUserName.setText((name != null && !name.isEmpty() ? name : "NexaUser") + " \uD83D\uDC4B");
    }

    private void setupListeners() {
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                animatePress(v);
                PopupMenu popup = new PopupMenu(requireContext(), v);
                popup.getMenuInflater().inflate(R.menu.menu_main, popup.getMenu());
                popup.setOnMenuItemClickListener(item -> {
                    int id = item.getItemId();
                    if (id == R.id.menu_settings)
                        navigateTo(new com.nexacity.app.ui.settings.SettingsFragment());
                    else if (id == R.id.menu_appearance || id == R.id.menu_theme)
                        showThemeDialog();
                    else if (id == R.id.menu_sign_out || id == R.id.menu_exit)
                        signOut();
                    return true;
                });
                popup.show();
            });
        }
        if (btnSearch != null) btnSearch.setOnClickListener(v -> {
            animatePress(v);
            navigateTo(new com.nexacity.app.ui.market.MarketFragment());
        });
        if (btnNotifications != null) btnNotifications.setOnClickListener(v -> {
            animatePress(v);
            Toast.makeText(requireContext(), getString(R.string.notifications), Toast.LENGTH_SHORT).show();
        });
        setupQuickAction(R.id.qaFood,   () -> navigateTo(new com.nexacity.app.ui.food.FoodFragment()));
        setupQuickAction(R.id.qaMarket, () -> navigateTo(new com.nexacity.app.ui.market.MarketFragment()));
        setupQuickAction(R.id.qaTaxi,   () -> navigateTo(new com.nexacity.app.ui.taxi.TaxiFragment()));
        setupQuickAction(R.id.qaRental, () -> navigateTo(new com.nexacity.app.ui.rental.RentalFragment()));
        setupSeeAll(R.id.btnSeeAllProducts,    () -> navigateTo(new com.nexacity.app.ui.market.MarketFragment()));
        setupSeeAll(R.id.btnSeeAllRestaurants, () -> navigateTo(new com.nexacity.app.ui.food.FoodFragment()));
        setupSeeAll(R.id.btnSeeAllRentals,     () -> navigateTo(new com.nexacity.app.ui.rental.RentalFragment()));
    }

    private void setupQuickAction(int id, Runnable action) {
        View v = getView() == null ? null : getView().findViewById(id);
        if (v != null) v.setOnClickListener(btn -> { animatePress(btn); action.run(); });
    }
    private void setupSeeAll(int id, Runnable action) {
        View v = getView() == null ? null : getView().findViewById(id);
        if (v != null) v.setOnClickListener(btn -> action.run());
    }

    private void setupRecyclerViews() {
        if (rvProducts != null)
            rvProducts.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        if (rvRestaurants != null)
            rvRestaurants.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        if (rvRentals != null)
            rvRentals.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
    }

    private void startEntranceAnimations() {
        View[] views = {homeHeader, homeSearchBar, quickActionsRow, promoBanner,
                        sectionProducts, rvProducts, sectionRestaurants,
                        rvRestaurants, sectionRentals, rvRentals};
        for (int i = 0; i < views.length; i++) {
            if (views[i] == null) continue;
            views[i].setAlpha(0f);
            views[i].setTranslationY(30f);
            views[i].animate().alpha(1f).translationY(0f)
                .setDuration(400).setStartDelay(60L + i * 55L)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
        }
    }

    private void loadData() {
        // Products — getProducts(category, q, brand, sort, page)
        RetrofitClient.api().getProducts(null, null, null, null, 1)
            .enqueue(new Callback<ApiResponse<List<ProductModel>>>() {
                @Override public void onResponse(@NonNull Call<ApiResponse<List<ProductModel>>> c,
                                                 @NonNull Response<ApiResponse<List<ProductModel>>> r) {
                    if (getActivity() == null || !r.isSuccessful() || r.body() == null || r.body().data == null) return;
                    List<ProductModel> list = r.body().data;
                    if (list.size() > 6) list = list.subList(0, 6);
                    final List<ProductModel> finalList = list;
                    if (rvProducts != null) {
                        rvProducts.setAdapter(new HomeProductAdapter(finalList, p ->
                            com.nexacity.app.ui.market.ProductDetailBottomSheet
                                .newInstance(p)
                                .show(getChildFragmentManager(), "product")));
                        animateRecycler(rvProducts);
                    }
                }
                @Override public void onFailure(@NonNull Call<ApiResponse<List<ProductModel>>> c, @NonNull Throwable t) {}
            });

        // Restaurants — getRestaurants(cuisine, q, page)
        RetrofitClient.api().getRestaurants(null, null, 1)
            .enqueue(new Callback<ApiResponse<List<RestaurantModel>>>() {
                @Override public void onResponse(@NonNull Call<ApiResponse<List<RestaurantModel>>> c,
                                                 @NonNull Response<ApiResponse<List<RestaurantModel>>> r) {
                    if (getActivity() == null || !r.isSuccessful() || r.body() == null || r.body().data == null) return;
                    List<RestaurantModel> list = r.body().data;
                    if (list.size() > 5) list = list.subList(0, 5);
                    final List<RestaurantModel> finalList = list;
                    if (rvRestaurants != null) {
                        rvRestaurants.setAdapter(new HomeRestaurantAdapter(finalList, rest ->
                            com.nexacity.app.ui.food.RestaurantDetailBottomSheet
                                .newInstance(rest)
                                .show(getChildFragmentManager(), "restaurant")));
                        animateRecycler(rvRestaurants);
                    }
                }
                @Override public void onFailure(@NonNull Call<ApiResponse<List<RestaurantModel>>> c, @NonNull Throwable t) {}
            });

        // Rentals — getRentals(type, period, min, max, page)
        RetrofitClient.api().getRentals(null, null, null, null, 1)
            .enqueue(new Callback<ApiResponse<PagedResult<RentalModel>>>() {
                @Override public void onResponse(@NonNull Call<ApiResponse<PagedResult<RentalModel>>> c,
                                                 @NonNull Response<ApiResponse<PagedResult<RentalModel>>> r) {
                    if (getActivity() == null || !r.isSuccessful() || r.body() == null || r.body().data == null) return;
                    List<RentalModel> list = r.body().data.content;
                    if (list == null) return;
                    if (list.size() > 5) list = list.subList(0, 5);
                    final List<RentalModel> finalList = list;
                    if (rvRentals != null) {
                        rvRentals.setAdapter(new HomeRentalAdapter(finalList, rental ->
                            com.nexacity.app.ui.rental.RentalDetailSheet
                                .newInstance(rental)
                                .show(getChildFragmentManager(), "rental")));
                        animateRecycler(rvRentals);
                    }
                }
                @Override public void onFailure(@NonNull Call<ApiResponse<PagedResult<RentalModel>>> c, @NonNull Throwable t) {}
            });
    }

    private void animateRecycler(RecyclerView rv) {
        rv.post(() -> {
            for (int i = 0; i < rv.getChildCount(); i++) {
                View child = rv.getChildAt(i);
                child.setAlpha(0f); child.setTranslationY(20f);
                child.animate().alpha(1f).translationY(0f)
                    .setDuration(300).setStartDelay(i * 50L)
                    .setInterpolator(new DecelerateInterpolator(2f)).start();
            }
        });
    }

    private void showThemeDialog() {
        String[] themes = {"\uD83C\uDF11 " + getString(R.string.theme_dark), "⚫ " + getString(R.string.theme_amoled), "\uD83D\uDC9C " + getString(R.string.theme_purple), "\uD83D\uDC99 " + getString(R.string.theme_blue), "\uD83D\uDC9A " + getString(R.string.theme_green), "\uD83D\uDFE0 " + getString(R.string.theme_orange)};
        String[] keys   = {"dark","amoled","purple","blue","green","orange"};
        new android.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.appearance))
            .setItems(themes, (d, which) -> {
                ThemeManager.setTheme(requireContext(), keys[which]);
                requireActivity().recreate();
            }).show();
    }

    private void navigateTo(Fragment fragment) {
        requireActivity().getSupportFragmentManager()
            .beginTransaction()
            .setCustomAnimations(R.anim.slide_up, R.anim.fade_in)
            .replace(R.id.nav_host_fragment, fragment)
            .addToBackStack(null).commit();
    }

    private void signOut() {
        SessionManager.get(requireContext()).logout();
        startActivity(new android.content.Intent(requireContext(), com.nexacity.app.ui.auth.LoginActivity.class)
            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    private void animatePress(View v) {
        v.animate().scaleX(0.88f).scaleY(0.88f).setDuration(80)
            .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(150)
                .setInterpolator(new OvershootInterpolator(2.5f)).start()).start();
    }
}