package com.nexacity.app.ui.common;
import android.view.View;
import android.view.animation.*;
import androidx.recyclerview.widget.RecyclerView;

public abstract class AnimatedAdapter<VH extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<VH> {
    private int lastPosition = -1;

    protected void animateItem(View view, int position) {
        if (position > lastPosition) {
            view.setAlpha(0f);
            view.setTranslationY(40f);
            view.animate()
                .alpha(1f).translationY(0f)
                .setDuration(350)
                .setStartDelay(position * 40L)
                .setInterpolator(new DecelerateInterpolator(2f))
                .start();
            lastPosition = position;
        }
    }

    protected void animateClick(View view) {
        view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80)
            .withEndAction(() -> view.animate().scaleX(1f).scaleY(1f).setDuration(80).start()).start();
    }

    public void resetAnimation() { lastPosition = -1; }
}