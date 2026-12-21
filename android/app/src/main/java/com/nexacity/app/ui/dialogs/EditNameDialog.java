package com.nexacity.app.ui.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.nexacity.app.R;
import com.nexacity.app.utils.ThemeManager;

public class EditNameDialog extends DialogFragment {

    public interface EditNameListener {
        void onNameEntered(String name);
        void onExitApp();
    }

    private static final String ARG_CURRENT_NAME = "current_name";
    private EditNameListener listener;

    public static EditNameDialog newInstance(String currentName) {
        EditNameDialog d = new EditNameDialog();
        Bundle args = new Bundle();
        args.putString(ARG_CURRENT_NAME, currentName);
        d.setArguments(args);
        return d;
    }

    public void setListener(EditNameListener l) { this.listener = l; }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Context ctx = requireContext();
        Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View view = LayoutInflater.from(ctx).inflate(R.layout.dialog_edit_name, null, false);

        applyTheme(ctx, view);

        EditText editName = view.findViewById(R.id.editName);
        if (getArguments() != null) {
            String current = getArguments().getString(ARG_CURRENT_NAME, "");
            if (!TextUtils.isEmpty(current)) {
                editName.setText(current);
                editName.setSelection(current.length());
            }
        }

        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        Button btnExit = view.findViewById(R.id.btnExit);

        btnSave.setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                Toast.makeText(ctx, com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.msg_name_empty), Toast.LENGTH_SHORT).show();
                return;
            }
            if (listener != null) listener.onNameEntered(name);
            dismiss();
        });

        btnCancel.setOnClickListener(v -> dismiss());

        btnExit.setOnClickListener(v -> {
            if (listener != null) listener.onExitApp();
            requireActivity().finishAffinity();
        });

        dialog.setContentView(view);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(makeDialogBg(ctx));
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.9);
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            window.setAttributes(lp);
        }

        return dialog;
    }

    private void applyTheme(Context ctx, View root) {
        int bg = ThemeManager.getSurfaceColor(ctx);
        int accent = ThemeManager.getAccentColor(ctx);
        boolean isLight = isLightColor(bg);

        int textPrimary   = isLight ? Color.parseColor("#1A1A1F") : Color.WHITE;
        int textSecondary = isLight ? Color.parseColor("#80000000") : Color.parseColor("#99FFFFFF");
        int textHint      = isLight ? Color.parseColor("#55000000") : Color.parseColor("#55FFFFFF");
        int textLabel     = isLight ? Color.parseColor("#A0000000") : Color.parseColor("#7AFFFFFF");
        int inputFill     = isLight ? Color.parseColor("#08000000") : Color.parseColor("#0FFFFFFF");
        int inputStroke   = isLight ? Color.parseColor("#1A000000") : Color.parseColor("#26FFFFFF");
        int cancelColor   = isLight ? Color.parseColor("#80000000") : Color.parseColor("#B0FFFFFF");
        int exitColor     = Color.parseColor("#FF6B6B");

        ((TextView) root.findViewById(R.id.dialogTitle)).setTextColor(textPrimary);
        ((TextView) root.findViewById(R.id.dialogSubtitle)).setTextColor(textSecondary);
        ((TextView) root.findViewById(R.id.inputLabel)).setTextColor(textLabel);

        LinearLayout inputContainer = root.findViewById(R.id.inputContainer);
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(inputFill);
        inputBg.setCornerRadius(dp(12));
        inputBg.setStroke(dp(1), inputStroke);
        inputContainer.setBackground(inputBg);

        EditText edit = root.findViewById(R.id.editName);
        edit.setTextColor(textPrimary);
        edit.setHintTextColor(textHint);

        ((Button) root.findViewById(R.id.btnCancel)).setTextColor(cancelColor);
        ((Button) root.findViewById(R.id.btnExit)).setTextColor(exitColor);

        Button btnSave = root.findViewById(R.id.btnSave);
        btnSave.setBackground(makePrimaryButtonBg(accent));
        btnSave.setTextColor(Color.WHITE);
    }

    private GradientDrawable makeDialogBg(Context ctx) {
        int surface = ThemeManager.getSurfaceColor(ctx);
        boolean isLight = isLightColor(surface);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(surface);
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), isLight ? Color.parseColor("#15000000") : Color.parseColor("#22FFFFFF"));
        return bg;
    }

    private RippleDrawable makePrimaryButtonBg(int accent) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(accent);
        shape.setCornerRadius(dp(12));
        return new RippleDrawable(
                android.content.res.ColorStateList.valueOf(Color.parseColor("#33FFFFFF")),
                shape, null);
    }

    private boolean isLightColor(int color) {
        double luminance = (0.299 * Color.red(color)
                + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255;
        return luminance > 0.6;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}