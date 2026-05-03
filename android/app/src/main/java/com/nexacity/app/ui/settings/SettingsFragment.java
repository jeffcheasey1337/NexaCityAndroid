package com.nexacity.app.ui.settings;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import androidx.activity.result.*;
import androidx.activity.result.contract.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.utils.SessionManager;
import com.nexacity.app.utils.ThemeManager;
import de.hdodenhof.circleimageview.CircleImageView;
public class SettingsFragment extends Fragment {
    private ActivityResultLauncher<Intent> pickImage;
    @Override public void onCreate(@Nullable Bundle s) {
        super.onCreate(s);
        pickImage = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                Uri uri = result.getData().getData();
                SessionManager.get(requireContext()).saveAvatarUrl(uri.toString());
                // Обновить UI
                View v = getView();
                if (v != null) {
                    CircleImageView iv = v.findViewById(R.id.ivSettingsAvatar);
                    if (iv != null) Glide.with(this).load(uri).into(iv);
                }
            }
        });
    }
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_settings, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        CircleImageView ivAvatar = v.findViewById(R.id.ivSettingsAvatar);
        TextView tvName = v.findViewById(R.id.tvSettingsName);
        TextView tvEmail = v.findViewById(R.id.tvSettingsEmail);
        SessionManager sm = SessionManager.get(requireContext());
        if (tvName != null) tvName.setText(sm.getUserName());
        if (tvEmail != null) tvEmail.setText(sm.getEmail());
        String avatarUrl = sm.getAvatarUrl();
        if (ivAvatar != null && avatarUrl != null && !avatarUrl.isEmpty())
            Glide.with(this).load(avatarUrl).into(ivAvatar);
        // Смена аватарки
        if (ivAvatar != null) ivAvatar.setOnClickListener(b -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImage.launch(intent);
        });
        // Темы
        String[] themes = {ThemeManager.DARK, ThemeManager.AMOLED, ThemeManager.BLUE, ThemeManager.PURPLE, ThemeManager.LIGHT};
        String[] themeNames = {"🌑 Dark", "⬛ Amoled", "🔵 Ocean Blue", "🟣 Purple", "☀️ Light"};
        int[] themeColors = {0xFF121212, 0xFF000000, 0xFF0A1628, 0xFF12001A, 0xFFFFFFFF};
        LinearLayout llThemes = v.findViewById(R.id.llThemes);
        String currentTheme = ThemeManager.getTheme(requireContext());
        if (llThemes != null) {
            for (int i2 = 0; i2 < themes.length; i2++) {
                LinearLayout row = new LinearLayout(requireContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, 16, 0, 16);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                // Color circle
                View circle = new View(requireContext());
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(48, 48);
                lp.setMarginEnd(24);
                circle.setLayoutParams(lp);
                android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
                d.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                d.setColor(themeColors[i2]);
                d.setStroke(2, 0xFF444444);
                circle.setBackground(d);
                TextView tvTheme = new TextView(requireContext());
                tvTheme.setText(themeNames[i2]);
                tvTheme.setTextColor(0xFFFFFFFF);
                tvTheme.setTextSize(15);
                tvTheme.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                TextView tvCheck = new TextView(requireContext());
                tvCheck.setText(themes[i2].equals(currentTheme) ? "✓" : "");
                tvCheck.setTextColor(0xFF2979FF);
                tvCheck.setTextSize(18);
                row.addView(circle); row.addView(tvTheme); row.addView(tvCheck);
                final String theme = themes[i2];
                row.setOnClickListener(b -> {
                    ThemeManager.setTheme(requireContext(), theme);
                    // Перезапустить MainActivity с новой темой
android.content.Intent intent = new android.content.Intent(requireContext(), com.nexacity.app.MainActivity.class);
intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
requireActivity().startActivity(intent);
requireActivity().finish();
                });
                // Divider
                View div = new View(requireContext());
                div.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
                div.setBackgroundColor(0xFF2A2A2A);
                llThemes.addView(row);
                if (i2 < themes.length - 1) llThemes.addView(div);
            }
        }
        // Настройки уведомлений
        setupSwitch(v, R.id.swNotifOrders, "notif_orders", true);
        setupSwitch(v, R.id.swNotifTaxi, "notif_taxi", true);
        setupSwitch(v, R.id.swNotifPromo, "notif_promo", true);
        setupSwitch(v, R.id.swNotifSocial, "notif_social", false);
        // Другие настройки
        setupSwitch(v, R.id.swDarkMode, "dark_mode", true);
        setupSwitch(v, R.id.swAnalytics, "analytics", true);
        setupSwitch(v, R.id.swLocation, "location", true);
    }
    private void setupSwitch(View v, int id, String key, boolean defaultVal) {
        Switch sw = v.findViewById(id);
        if (sw == null) return;
        android.content.SharedPreferences prefs = requireContext().getSharedPreferences("nexacity_settings", 0);
        sw.setChecked(prefs.getBoolean(key, defaultVal));
        sw.setOnCheckedChangeListener((b, checked) -> prefs.edit().putBoolean(key, checked).apply());
    }
}