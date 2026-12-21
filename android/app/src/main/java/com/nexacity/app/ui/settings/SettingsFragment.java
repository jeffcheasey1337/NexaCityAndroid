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
import com.nexacity.app.ui.dialogs.EditNameDialog;
import com.nexacity.app.utils.SessionManager;
import com.nexacity.app.utils.ThemeManager;
import de.hdodenhof.circleimageview.CircleImageView;

public class SettingsFragment extends Fragment implements EditNameDialog.EditNameListener {

    private static final int PERMISSION_CODE    = 101;
    private static final int CALL_PHONE_CODE    = 201;
    private static final int READ_CONTACTS_CODE = 202;

    private ActivityResultLauncher<Intent> pickImage;
    private TextView tvCurrentName;
    private TextView tvSettingsName;

    @Override public void onCreate(@Nullable Bundle s) {
        super.onCreate(s);
        pickImage = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                Uri uri = result.getData().getData();
                SessionManager.get(requireContext()).saveAvatarUrl(uri.toString());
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
        tvSettingsName = v.findViewById(R.id.tvSettingsName);
        TextView tvEmail = v.findViewById(R.id.tvSettingsEmail);
        tvCurrentName = v.findViewById(R.id.tvCurrentName);
        SessionManager sm = SessionManager.get(requireContext());
        if (tvSettingsName != null) tvSettingsName.setText(sm.getUserName());
        if (tvEmail != null) tvEmail.setText(sm.getEmail());
        if (tvCurrentName != null) tvCurrentName.setText(sm.getUserName());
        String avatarUrl = sm.getAvatarUrl();
        if (ivAvatar != null && avatarUrl != null && !avatarUrl.isEmpty())
            Glide.with(this).load(avatarUrl).into(ivAvatar);
        if (ivAvatar != null) ivAvatar.setOnClickListener(b -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImage.launch(intent);
        });

        View btnEditName = v.findViewById(R.id.btnEditName);
        if (btnEditName != null) btnEditName.setOnClickListener(b -> {
            String currentName = SessionManager.get(requireContext()).getUserName();
            EditNameDialog dialog = EditNameDialog.newInstance(currentName);
            dialog.setListener(this);
            dialog.show(getChildFragmentManager(), "editName");
        });

        View btnEditEmail = v.findViewById(R.id.btnEditEmail);
        if (btnEditEmail != null) btnEditEmail.setOnClickListener(b ->
            Toast.makeText(requireContext(), com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.msg_email_soon), Toast.LENGTH_SHORT).show());

        String[] themes = {ThemeManager.DARK, ThemeManager.AMOLED, ThemeManager.BLUE, ThemeManager.PURPLE, ThemeManager.LIGHT};
        String[] themeNames = {"\uD83C\uDF11 " + getString(R.string.theme_dark), "\u2B1B " + getString(R.string.theme_amoled), "\uD83D\uDD35 " + getString(R.string.theme_blue), "\uD83D\uDFE3 " + getString(R.string.theme_purple), "\u2600\uFE0F " + getString(R.string.theme_light)};
        int[] themeColors = {0xFF121212, 0xFF000000, 0xFF0A1628, 0xFF12001A, 0xFFFFFFFF};
        LinearLayout llThemes = v.findViewById(R.id.llThemes);
        String currentTheme = ThemeManager.getTheme(requireContext());
        if (llThemes != null) {
            for (int i2 = 0; i2 < themes.length; i2++) {
                LinearLayout row = new LinearLayout(requireContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, 16, 0, 16);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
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
                tvCheck.setText(themes[i2].equals(currentTheme) ? "\u2714" : "");
                tvCheck.setTextColor(0xFF2979FF);
                tvCheck.setTextSize(18);
                row.addView(circle); row.addView(tvTheme); row.addView(tvCheck);
                final String theme = themes[i2];
                row.setOnClickListener(b -> {
                    ThemeManager.setTheme(requireContext(), theme);
                    android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
                    handler.postDelayed(() -> {
                        Intent intent2 = requireActivity().getPackageManager()
                            .getLaunchIntentForPackage(requireActivity().getPackageName());
                        if (intent2 != null) {
                            intent2.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            requireActivity().startActivity(intent2);
                        }
                        android.os.Process.killProcess(android.os.Process.myPid());
                    }, 200);
                });
                View div = new View(requireContext());
                div.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
                div.setBackgroundColor(0xFF2A2A2A);
                llThemes.addView(row);
                if (i2 < themes.length - 1) llThemes.addView(div);
            }
        }

        // Язык интерфейса
        LinearLayout llLanguage = v.findViewById(R.id.llLanguage);
        if (llLanguage != null) {
            String curLang = com.nexacity.app.utils.LocaleManager.get(requireContext());
            String[] langCodes = {com.nexacity.app.utils.LocaleManager.RU, com.nexacity.app.utils.LocaleManager.EN};
            String[] langNames = {"\uD83C\uDDF7\uD83C\uDDFA " + getString(R.string.lang_ru), "\uD83C\uDDEC\uD83C\uDDE7 " + getString(R.string.lang_en)};
            for (int li = 0; li < langCodes.length; li++) {
                LinearLayout row = new LinearLayout(requireContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, 16, 0, 16);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                TextView tvName = new TextView(requireContext());
                tvName.setText(langNames[li]);
                tvName.setTextColor(0xFFFFFFFF);
                tvName.setTextSize(15);
                tvName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                TextView tvCheck = new TextView(requireContext());
                tvCheck.setText(langCodes[li].equals(curLang) ? "\u2714" : "");
                tvCheck.setTextColor(0xFF2979FF);
                tvCheck.setTextSize(18);
                row.addView(tvName); row.addView(tvCheck);
                final String code = langCodes[li];
                row.setOnClickListener(b -> {
                    if (!code.equals(com.nexacity.app.utils.LocaleManager.get(requireContext())))
                        com.nexacity.app.utils.LocaleManager.set(requireContext(), code);
                });
                llLanguage.addView(row);
                if (li < langCodes.length - 1) {
                    View div = new View(requireContext());
                    div.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
                    div.setBackgroundColor(0xFF2A2A2A);
                    llLanguage.addView(div);
                }
            }
        }

        setupNotificationButton(v);
        setupLab5Buttons(v);

        setupSwitch(v, R.id.swNotifOrders, "notif_orders", true);
        setupSwitch(v, R.id.swNotifTaxi, "notif_taxi", true);
        setupSwitch(v, R.id.swNotifPromo, "notif_promo", true);
        setupSwitch(v, R.id.swNotifSocial, "notif_social", false);
        setupSwitch(v, R.id.swDarkMode, "dark_mode", true);
        setupSwitch(v, R.id.swAnalytics, "analytics", true);
        setupSwitch(v, R.id.swLocation, "location", true);

        ToggleButton toggleBold = v.findViewById(R.id.toggleBold);
        ToggleButton toggleItalic = v.findViewById(R.id.toggleItalic);
        ImageButton btnPlus = v.findViewById(R.id.btnTextPlus);
        ImageButton btnMinus = v.findViewById(R.id.btnTextMinus);
        TextView tvSize = v.findViewById(R.id.tvTextSize);
        EditText etSample = v.findViewById(R.id.etSampleText);
        RadioButton rbSans = v.findViewById(R.id.rbSans);
        RadioButton rbSerif = v.findViewById(R.id.rbSerif);
        RadioButton rbMono = v.findViewById(R.id.rbMono);
        final float[] textSize = {16f};
        if (toggleBold != null) toggleBold.setOnCheckedChangeListener((btn, checked) -> {
            if (etSample == null) return;
            boolean italic = toggleItalic != null && toggleItalic.isChecked();
            if (checked && italic) etSample.setTypeface(etSample.getTypeface(), android.graphics.Typeface.BOLD_ITALIC);
            else if (checked) etSample.setTypeface(etSample.getTypeface(), android.graphics.Typeface.BOLD);
            else if (italic) etSample.setTypeface(etSample.getTypeface(), android.graphics.Typeface.ITALIC);
            else etSample.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL);
        });
        if (toggleItalic != null) toggleItalic.setOnCheckedChangeListener((btn, checked) -> {
            if (etSample == null) return;
            boolean bold = toggleBold != null && toggleBold.isChecked();
            if (checked && bold) etSample.setTypeface(etSample.getTypeface(), android.graphics.Typeface.BOLD_ITALIC);
            else if (checked) etSample.setTypeface(etSample.getTypeface(), android.graphics.Typeface.ITALIC);
            else if (bold) etSample.setTypeface(etSample.getTypeface(), android.graphics.Typeface.BOLD);
            else etSample.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL);
        });
        if (btnPlus != null) btnPlus.setOnClickListener(b -> {
            if (textSize[0] <= 32) textSize[0] += 2;
            if (etSample != null) etSample.setTextSize(textSize[0]);
            if (tvSize != null) tvSize.setText(String.valueOf((int)textSize[0]));
        });
        if (btnMinus != null) btnMinus.setOnClickListener(b -> {
            if (textSize[0] >= 12) textSize[0] -= 2;
            if (etSample != null) etSample.setTextSize(textSize[0]);
            if (tvSize != null) tvSize.setText(String.valueOf((int)textSize[0]));
        });
        if (rbSans != null) rbSans.setOnClickListener(b -> { if (etSample != null) etSample.setTypeface(android.graphics.Typeface.SANS_SERIF, etSample.getTypeface().getStyle()); });
        if (rbSerif != null) rbSerif.setOnClickListener(b -> { if (etSample != null) etSample.setTypeface(android.graphics.Typeface.SERIF, etSample.getTypeface().getStyle()); });
        if (rbMono != null) rbMono.setOnClickListener(b -> { if (etSample != null) etSample.setTypeface(android.graphics.Typeface.MONOSPACE, etSample.getTypeface().getStyle()); });
    }

    @Override public void onNameEntered(String name) {
        SessionManager.get(requireContext()).saveUserName(name);
        if (tvSettingsName != null) tvSettingsName.setText(name);
        if (tvCurrentName != null) tvCurrentName.setText(name);
        Toast.makeText(requireContext(), com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.msg_name_updated, name), Toast.LENGTH_SHORT).show();
    }

    private void setupSwitch(View v, int id, String key, boolean defaultVal) {
        Switch sw = v.findViewById(id);
        if (sw == null) return;
        android.content.SharedPreferences prefs = requireContext().getSharedPreferences("nexacity_settings", 0);
        sw.setChecked(prefs.getBoolean(key, defaultVal));
        sw.setOnCheckedChangeListener((b, checked) -> prefs.edit().putBoolean(key, checked).apply());
    }

    // ===== LAB 4: Notifications =====
    private void setupNotificationButton(View v) {
        View btn = v.findViewById(R.id.btnTestNotification);
        if (btn == null) return;
        btn.setOnClickListener(b -> sendTestNotification());
    }

    private void sendTestNotification() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(requireContext(),
                    android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_CODE);
                return;
            }
        }
        showStatusBarNotification();
    }

    private void showStatusBarNotification() {
        String channelId = "nexacity_test_channel";
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel = new android.app.NotificationChannel(
                    channelId, com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.notif_channel_name), android.app.NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.notif_channel_desc));
            android.app.NotificationManager nm = requireContext().getSystemService(android.app.NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
        android.content.Intent intent = new android.content.Intent(requireContext(), com.nexacity.app.MainActivity.class);
        intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(
                requireContext(), 0, intent, android.app.PendingIntent.FLAG_IMMUTABLE);
        androidx.core.app.NotificationCompat.Builder builder =
                new androidx.core.app.NotificationCompat.Builder(requireContext(), channelId)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("NexaCity")
                        .setContentText(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.notif_test_text))
                        .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);
        androidx.core.app.NotificationManagerCompat.from(requireContext()).notify(42, builder.build());
    }

    // ===== LAB 5: Activity & Intents =====
    private void setupLab5Buttons(View v) {
        View btnLifecycle = v.findViewById(R.id.btnOpenLifecycle);
        if (btnLifecycle != null) btnLifecycle.setOnClickListener(b -> {
            Intent intent = new Intent(requireContext(), com.nexacity.app.ui.lifecycle.LifecycleActivity.class);
            startActivity(intent);
        });
        View btnSensors = v.findViewById(R.id.btnOpenSensors);
        if (btnSensors != null) btnSensors.setOnClickListener(b -> startActivity(
                new Intent(requireContext(), com.nexacity.app.ui.sensor.SensorActivity.class)));
        View btnTouch = v.findViewById(R.id.btnOpenTouch);
        if (btnTouch != null) btnTouch.setOnClickListener(b -> startActivity(
                new Intent(requireContext(), com.nexacity.app.ui.touch.TouchActivity.class)));
        View btnCall = v.findViewById(R.id.btnCallPhone);
        if (btnCall != null) btnCall.setOnClickListener(b -> checkAndCall());
        View btnContacts = v.findViewById(R.id.btnOpenContacts);
        if (btnContacts != null) btnContacts.setOnClickListener(b -> checkAndOpenContacts());
    }

    private void checkAndCall() {
        if (androidx.core.content.ContextCompat.checkSelfPermission(requireContext(),
                android.Manifest.permission.CALL_PHONE)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{android.Manifest.permission.CALL_PHONE}, CALL_PHONE_CODE);
        } else {
            makeCall();
        }
    }

    private void makeCall() {
        Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:+79990000000"));
        startActivity(intent);
    }

    private void checkAndOpenContacts() {
        if (androidx.core.content.ContextCompat.checkSelfPermission(requireContext(),
                android.Manifest.permission.READ_CONTACTS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{android.Manifest.permission.READ_CONTACTS}, READ_CONTACTS_CODE);
        } else {
            openContacts();
        }
    }

    private void openContacts() {
        Intent intent = new Intent(Intent.ACTION_VIEW, android.provider.ContactsContract.Contacts.CONTENT_URI);
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CODE && grantResults.length > 0
                && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            showStatusBarNotification();
        } else if (requestCode == CALL_PHONE_CODE && grantResults.length > 0
                && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            makeCall();
        } else if (requestCode == READ_CONTACTS_CODE && grantResults.length > 0
                && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            openContacts();
        }
    }

    @Override
    public void onExitApp() {
        if (getActivity() != null) getActivity().finishAffinity();
    }
}