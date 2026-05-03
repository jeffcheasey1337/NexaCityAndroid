package com.nexacity.app;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import com.nexacity.app.databinding.ActivityMainBinding;
import com.nexacity.app.utils.SessionManager;
import com.nexacity.app.utils.ThemeManager;
import com.nexacity.app.ui.auth.LoginActivity;
public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding b;
    private NavController nav;
    @Override protected void onCreate(Bundle s) {
        setTheme(ThemeManager.getThemeResId(this));
        super.onCreate(s);
        if (!SessionManager.get(this).isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish(); return;
        }
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        // Применить фоновый цвет
        getWindow().getDecorView().setBackgroundColor(ThemeManager.getBgColor(this));
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        // Применить цвета к root
        b.getRoot().setBackgroundColor(ThemeManager.getBgColor(this));
        b.bottomBar.setBackgroundColor(ThemeManager.getSurfaceColor(this));
        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
            .findFragmentById(R.id.nav_host_fragment);
        nav = navHost.getNavController();
        setupNav();
    }
    private void setupNav() {
        b.btnHome.setOnClickListener(v -> nav.navigate(R.id.homeFragment));
        b.btnMarket.setOnClickListener(v -> nav.navigate(R.id.marketFragment));
        b.btnFood.setOnClickListener(v -> nav.navigate(R.id.foodFragment));
        b.btnTaxi.setOnClickListener(v -> nav.navigate(R.id.taxiFragment));
        b.btnRental.setOnClickListener(v -> nav.navigate(R.id.rentalFragment));
        b.btnCart.setOnClickListener(v -> nav.navigate(R.id.cartFragment));
        b.btnProfile.setOnClickListener(v -> nav.navigate(R.id.profileFragment));
    }
}