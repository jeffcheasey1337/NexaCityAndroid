package com.nexacity.app.ui.touch;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.nexacity.app.R;

public class TouchActivity extends AppCompatActivity
        implements GestureDetector.OnGestureListener,
        GestureDetector.OnDoubleTapListener {

    private TextView tvDownX, tvDownY;
    private TextView tvMoveX, tvMoveY;
    private TextView tvUpX, tvUpY;
    private TextView tvVelX, tvVelY;
    private TextView tvGesture;

    private GestureDetector gestureDetector;
    private VelocityTracker velocityTracker = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_touch);

        tvDownX  = findViewById(R.id.tvDownX);
        tvDownY  = findViewById(R.id.tvDownY);
        tvMoveX  = findViewById(R.id.tvMoveX);
        tvMoveY  = findViewById(R.id.tvMoveY);
        tvUpX    = findViewById(R.id.tvUpX);
        tvUpY    = findViewById(R.id.tvUpY);
        tvVelX   = findViewById(R.id.tvVelX);
        tvVelY   = findViewById(R.id.tvVelY);
        tvGesture = findViewById(R.id.tvGesture);

        gestureDetector = new GestureDetector(this, this);
        gestureDetector.setOnDoubleTapListener(this);

        View touchArea = findViewById(R.id.touchArea);
        touchArea.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            handleTouch(event);
            return true;
        });

        Button btnBack = findViewById(R.id.btnTouchBack);
        btnBack.setOnClickListener(v -> finish());

        Button btnClear = findViewById(R.id.btnTouchClear);
        btnClear.setOnClickListener(v -> {
            tvDownX.setText("-"); tvDownY.setText("-");
            tvMoveX.setText("-"); tvMoveY.setText("-");
            tvUpX.setText("-");   tvUpY.setText("-");
            tvVelX.setText("-");  tvVelY.setText("-");
            tvGesture.setText("-");
        });
    }

    private void handleTouch(MotionEvent event) {
        int action = event.getActionMasked();
        int index = event.getActionIndex();
        int pointerId = event.getPointerId(index);
        String x = String.valueOf((int) event.getX());
        String y = String.valueOf((int) event.getY());

        switch (action) {
            case MotionEvent.ACTION_DOWN:
                if (velocityTracker == null) velocityTracker = VelocityTracker.obtain();
                else velocityTracker.clear();
                velocityTracker.addMovement(event);
                tvDownX.setText(x); tvDownY.setText(y);
                tvMoveX.setText("-"); tvMoveY.setText("-");
                tvUpX.setText("-");   tvUpY.setText("-");
                break;

            case MotionEvent.ACTION_MOVE:
                if (velocityTracker != null) {
                    velocityTracker.addMovement(event);
                    velocityTracker.computeCurrentVelocity(1000);
                    tvVelX.setText(String.valueOf((int) velocityTracker.getXVelocity(pointerId)));
                    tvVelY.setText(String.valueOf((int) velocityTracker.getYVelocity(pointerId)));
                }
                tvMoveX.setText(x); tvMoveY.setText(y);
                tvUpX.setText("-");  tvUpY.setText("-");
                break;

            case MotionEvent.ACTION_UP:
                tvUpX.setText(x); tvUpY.setText(y);
                tvMoveX.setText("-"); tvMoveY.setText("-");
                break;

            case MotionEvent.ACTION_CANCEL:
                if (velocityTracker != null) { velocityTracker.recycle(); velocityTracker = null; }
                break;
        }
    }

    // ---- GestureDetector.OnGestureListener ----
    @Override public boolean onDown(@NonNull MotionEvent e) { return true; }
    @Override public void onShowPress(@NonNull MotionEvent e) { tvGesture.setText("onShowPress"); }
    @Override public boolean onSingleTapUp(@NonNull MotionEvent e) { tvGesture.setText("onSingleTapUp"); return true; }
    @Override public boolean onScroll(@Nullable MotionEvent e1, @NonNull MotionEvent e2, float dX, float dY) { tvGesture.setText("onScroll"); return true; }
    @Override public void onLongPress(@NonNull MotionEvent e) { tvGesture.setText("onLongPress"); }
    @Override public boolean onFling(@Nullable MotionEvent e1, @NonNull MotionEvent e2, float vX, float vY) { tvGesture.setText("onFling  vX=" + (int)vX + "  vY=" + (int)vY); return true; }

    // ---- GestureDetector.OnDoubleTapListener ----
    @Override public boolean onSingleTapConfirmed(@NonNull MotionEvent e) { tvGesture.setText("onSingleTapConfirmed"); return true; }
    @Override public boolean onDoubleTap(@NonNull MotionEvent e) { tvGesture.setText("onDoubleTap"); return true; }
    @Override public boolean onDoubleTapEvent(@NonNull MotionEvent e) { tvGesture.setText("onDoubleTapEvent"); return true; }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (velocityTracker != null) { velocityTracker.recycle(); velocityTracker = null; }
    }
}