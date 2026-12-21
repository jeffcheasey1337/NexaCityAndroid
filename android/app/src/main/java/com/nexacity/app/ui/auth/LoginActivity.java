package com.nexacity.app.ui.auth;
import android.animation.*;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.nexacity.app.MainActivity;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.*;
import retrofit2.*;

public class LoginActivity extends AppCompatActivity {
    private boolean isRegister = false;
    private boolean passVisible = false;
    private EditText etEmail, etPassword, etName;
    private TextView btnLogin, tvError, tvForgot, tabLogin, tabRegister, btnTogglePass;
    private View nameField, formCard, logoContainer;
    private ProgressBar progress;

    @Override protected void onCreate(Bundle s) {
        ThemeManager.setTheme(this, ThemeManager.getTheme(this));
        setTheme(ThemeManager.getThemeResId(this));
        super.onCreate(s);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etName = findViewById(R.id.etName);
        btnLogin = findViewById(R.id.btnLogin);
        tvError = findViewById(R.id.tvError);
        tvForgot = findViewById(R.id.tvForgot);
        tabLogin = findViewById(R.id.tabLogin);
        tabRegister = findViewById(R.id.tabRegister);
        btnTogglePass = findViewById(R.id.btnTogglePass);
        nameField = findViewById(R.id.nameField);
        formCard = findViewById(R.id.formCard);
        logoContainer = findViewById(R.id.logoContainer);
        progress = findViewById(R.id.progressLogin);

        // Entrance animations
        animateEntrance();

        // Tab switching
        tabLogin.setOnClickListener(v -> switchTab(false));
        tabRegister.setOnClickListener(v -> switchTab(true));

        // Toggle password
        btnTogglePass.setOnClickListener(v -> {
            passVisible = !passVisible;
            if (passVisible) {
                etPassword.setTransformationMethod(null);
                btnTogglePass.setText("\uD83D\uDC41\uFE0F\u200D\uD83D\uDDE8\uFE0F");
            } else {
                etPassword.setTransformationMethod(new PasswordTransformationMethod());
                btnTogglePass.setText("\uD83D\uDC41\uFE0F");
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        btnLogin.setOnClickListener(v -> {
            animateButton(v);
            handleAuth();
        });
    }

    private void animateEntrance() {
        if (logoContainer != null) {
            logoContainer.setAlpha(0f);
            logoContainer.setTranslationY(-30f);
            logoContainer.animate().alpha(1f).translationY(0f)
                .setDuration(600).setStartDelay(200)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
        }
        if (formCard != null) {
            formCard.setAlpha(0f);
            formCard.setTranslationY(40f);
            formCard.animate().alpha(1f).translationY(0f)
                .setDuration(600).setStartDelay(400)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
        }
    }

    private void animateButton(View v) {
        v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100)
            .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(100).start()).start();
    }

    private void switchTab(boolean register) {
        isRegister = register;
        if (register) {
            tabRegister.setBackgroundResource(R.drawable.bg_button_gradient);
            tabRegister.setTextColor(Color.WHITE);
            tabLogin.setBackground(null);
            tabLogin.setTextColor(0xFF94A3B8);
            btnLogin.setText(getString(R.string.ui_create_account));
        } else {
            tabLogin.setBackgroundResource(R.drawable.bg_button_gradient);
            tabLogin.setTextColor(Color.WHITE);
            tabRegister.setBackground(null);
            tabRegister.setTextColor(0xFF94A3B8);
            btnLogin.setText(getString(R.string.btn_login));
        }
        // Animate name field
        if (nameField != null) {
            if (register) {
                nameField.setVisibility(View.VISIBLE);
                nameField.setAlpha(0f); nameField.setTranslationY(-20f);
                nameField.animate().alpha(1f).translationY(0f).setDuration(300).start();
            } else {
                nameField.animate().alpha(0f).translationY(-20f).setDuration(200)
                    .withEndAction(() -> nameField.setVisibility(View.GONE)).start();
            }
        }
        if (tvError != null) tvError.setVisibility(View.GONE);
    }

    private void handleAuth() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        if (email.isEmpty() || password.isEmpty()) {
            showError(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.reg_fill_all));
            return;
        }
        setLoading(true);
        if (isRegister) {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) { showError(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.login_enter_name)); setLoading(false); return; }
            RetrofitClient.api().register(createRegisterRequest(name, email, password))
                .enqueue(new Callback<ApiResponse<AuthResult>>() {
                    @Override public void onResponse(Call<ApiResponse<AuthResult>> c, Response<ApiResponse<AuthResult>> r) {
                        handleAuthResponse(r);
                    }
                    @Override public void onFailure(Call<ApiResponse<AuthResult>> c, Throwable t) {
                        runOnUiThread(() -> { setLoading(false); showError(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.login_conn_error)); });
                    }
                });
        } else {
            RetrofitClient.api().login(new LoginRequest(email, password))
                .enqueue(new Callback<ApiResponse<AuthResult>>() {
                    @Override public void onResponse(Call<ApiResponse<AuthResult>> c, Response<ApiResponse<AuthResult>> r) {
                        handleAuthResponse(r);
                    }
                    @Override public void onFailure(Call<ApiResponse<AuthResult>> c, Throwable t) {
                        runOnUiThread(() -> { setLoading(false); showError(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.login_conn_error)); });
                    }
                });
        }
    }

    private RegisterRequest createRegisterRequest(String name, String email, String password) {
        RegisterRequest req = new RegisterRequest();
        req.name = name;
        req.email = email;
        req.password = password;
        return req;
    }
    private void handleAuthResponse(Response<ApiResponse<AuthResult>> r) {
        try {
            String errBody = r.errorBody() != null ? r.errorBody().string() : "null";
            String okBody = r.body() != null ? new com.google.gson.Gson().toJson(r.body()) : "null";
            android.util.Log.e("AUTH", "code=" + r.code() + " err=" + errBody + " ok=" + okBody);
        } catch (Exception ex) { android.util.Log.e("AUTH", "log error: " + ex.getMessage()); }
        runOnUiThread(() -> {
            setLoading(false);
            if (r.isSuccessful() && r.body() != null && r.body().data != null) {
                AuthResult auth = r.body().data;
                SessionManager sm = SessionManager.get(this);
                sm.saveTokens(auth.accessToken, auth.refreshToken);
                if (auth.user != null) {
                    sm.saveUserName(auth.user.name);
                    if (auth.user != null) sm.saveSession(auth.accessToken, auth.refreshToken, auth.user);
                }
                // Animate out then start main
                if (formCard != null) {
                    formCard.animate().alpha(0f).translationY(-20f).setDuration(300)
                        .withEndAction(this::goToMain).start();
                } else { goToMain(); }
            } else {
                String msg = com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.login_invalid);
                if (r.errorBody() != null) {
                    try {
                        String errStr = r.errorBody().string();
                        com.google.gson.JsonObject obj = new com.google.gson.Gson().fromJson(errStr, com.google.gson.JsonObject.class);
                        if (obj.has("message") && !obj.get("message").isJsonNull()) msg = obj.get("message").getAsString();
                    } catch (Exception ignored) {}
                } else if (r.body() != null && r.body().message != null) {
                    msg = r.body().message;
                }
                showError(msg);
            }
        });
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
        overridePendingTransition(R.anim.fade_in, R.anim.fade_in);
    }

    private void showError(String msg) {
        if (tvError != null) {
            tvError.setText(msg);
            tvError.setVisibility(View.VISIBLE);
            tvError.setAlpha(0f);
            tvError.animate().alpha(1f).setDuration(300).start();
        }
    }
    private void setLoading(boolean loading) {
        if (progress != null) progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (btnLogin != null) btnLogin.setAlpha(loading ? 0.5f : 1f);
        if (btnLogin != null) btnLogin.setEnabled(!loading);
    }
}