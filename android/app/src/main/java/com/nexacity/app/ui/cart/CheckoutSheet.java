package com.nexacity.app.ui.cart;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nexacity.app.R;
public class CheckoutSheet extends BottomSheetDialogFragment {
    public interface OnConfirm { void onConfirm(String address, String payMethod); }
    private static final String ARG_TOTAL = "total";
    private static final String ARG_COUNT = "count";
    private OnConfirm listener;
    public static CheckoutSheet newInstance(double total, int count) {
        CheckoutSheet f = new CheckoutSheet();
        Bundle b = new Bundle();
        b.putDouble(ARG_TOTAL, total);
        b.putInt(ARG_COUNT, count);
        f.setArguments(b);
        return f;
    }
    public void setOnConfirmListener(OnConfirm l) { this.listener = l; }
    @Override public void onStart() {
        super.onStart();
        com.google.android.material.bottomsheet.BottomSheetDialog d = (com.google.android.material.bottomsheet.BottomSheetDialog) getDialog();
        if (d != null) {
            android.view.View bs = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bs != null) bs.setBackgroundColor(com.nexacity.app.utils.ThemeManager.getBgColor(requireContext()));
        }
    }
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.sheet_checkout, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        Bundle args = getArguments();
        if (args == null) return;
        TextView tvTotal = v.findViewById(R.id.tvCheckoutTotal);
        TextView tvCount = v.findViewById(R.id.tvCheckoutCount);
        EditText etAddress = v.findViewById(R.id.etCheckoutAddress);
        RadioGroup rgPayment = v.findViewById(R.id.rgPayment);
        TextView btnConfirm = v.findViewById(R.id.btnConfirmOrder);
        if (tvTotal != null) tvTotal.setText(String.format("%.0f ₽", args.getDouble(ARG_TOTAL)));
        if (tvCount != null) tvCount.setText(args.getInt(ARG_COUNT) + " items");
        if (btnConfirm != null) btnConfirm.setOnClickListener(b -> {
            String address = etAddress != null ? etAddress.getText().toString().trim() : "";
            if (address.isEmpty()) { if (etAddress != null) etAddress.setError(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.addr_required)); return; }
            String pay = "Cash";
            if (rgPayment != null) {
                int id = rgPayment.getCheckedRadioButtonId();
                if (id == R.id.rbCard) pay = "Card";
                else if (id == R.id.rbOnline) pay = "Online";
            }
            if (listener != null) listener.onConfirm(address, pay);
            dismiss();
        });
    }
}