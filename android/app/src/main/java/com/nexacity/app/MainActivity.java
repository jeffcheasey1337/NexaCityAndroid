package com.nexacity.app;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.view.animation.*;
import android.widget.LinearLayout;
import android.widget.TextView;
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
    private int currentTab = 0;
    private LinearLayout[] tabs;
    private TextView[] labels;

    @Override protected void onCreate(Bundle s) {
        setTheme(ThemeManager.getThemeResId(getApplicationContext()));
        super.onCreate(s);
        if (!SessionManager.get(this).isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish(); return;
        }
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setBackgroundColor(ThemeManager.getBgColor(this));
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        b.getRoot().setBackgroundColor(ThemeManager.getBgColor(this));
        b.bottomBar.setBackgroundColor(0xE0000000);

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
            .findFragmentById(R.id.nav_host_fragment);
        nav = navHost.getNavController();

        tabs = new LinearLayout[]{b.btnHome, b.btnMarket, b.btnFood, b.btnTaxi, b.btnRental, b.btnCart, b.btnProfile};
        labels = new TextView[]{
            b.btnHome.findViewById(R.id.lblHome),
            b.btnMarket.findViewById(R.id.lblMarket),
            b.btnFood.findViewById(R.id.lblFood),
            b.btnTaxi.findViewById(R.id.lblTaxi),
            b.btnRental.findViewById(R.id.lblRental),
            b.btnCart.findViewById(R.id.lblCart),
            b.btnProfile.findViewById(R.id.lblProfile)
        };

        int[] destinations = {R.id.homeFragment, R.id.marketFragment, R.id.foodFragment,
            R.id.taxiFragment, R.id.rentalFragment, R.id.cartFragment, R.id.profileFragment};

        for (int i = 0; i < tabs.length; i++) {
            final int idx = i;
            final int dest = destinations[i];
            tabs[i].setOnClickListener(v -> {
                if (currentTab != idx) {
                    selectTab(idx);
                    nav.navigate(dest);
                }
            });
        }
        selectTab(0);
    }

    private void selectTab(int idx) {
        int accent = ThemeManager.getAccentColor(this);
        for (int i = 0; i < tabs.length; i++) {
            boolean active = i == idx;
            if (labels[i] != null) {
                labels[i].setTextColor(active ? accent : 0xFF94A3B8);
            }
            // Scale animation
            android.widget.ImageView icon = (android.widget.ImageView) tabs[i].getChildAt(0);
            android.widget.TextView lbl = (android.widget.TextView) tabs[i].getChildAt(1);
            int col = active ? 0xFF4F8EFF : 0xFF475569;
            if (icon != null) icon.setColorFilter(col, android.graphics.PorterDuff.Mode.SRC_IN);
            if (lbl != null) lbl.setTextColor(col);
            tabs[i].animate().scaleX(active ? 1.1f : 1f).scaleY(active ? 1.1f : 1f)
                .setDuration(200).setInterpolator(new OvershootInterpolator(2f)).start();
        }
        currentTab = idx;
    }

    @Override public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override public boolean onOptionsItemSelected(android.view.MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_search) { nav.navigate(R.id.marketFragment); return true; }
        else if (id == R.id.menu_settings) { nav.navigate(R.id.settingsFragment); return true; }
        else if (id == R.id.menu_notifications) {
            android.widget.Toast.makeText(this, com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.msg_notifications_soon), android.widget.Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menu_theme) { return true; }
        else if (id == R.id.menu_exit) {
            SessionManager.get(this).clear();
            startActivity(new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}