package com.nexacity.app.glide;
import android.content.Context;
import com.bumptech.glide.Glide;
import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.Registry;
import com.bumptech.glide.annotation.GlideModule;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.module.AppGlideModule;
import com.bumptech.glide.request.RequestOptions;
import androidx.annotation.NonNull;
@GlideModule
public class NexaGlideModule extends AppGlideModule {
    @Override public void applyOptions(@NonNull Context context, @NonNull GlideBuilder builder) {
        builder.setDefaultRequestOptions(
            new RequestOptions()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .timeout(15000)
        );
    }
}