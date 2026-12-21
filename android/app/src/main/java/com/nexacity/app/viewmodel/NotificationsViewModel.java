package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import retrofit2.*;
import java.util.List;
public class NotificationsViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<List<NotificationModel>>> notifications = new MutableLiveData<>();
    public NotificationsViewModel(@NonNull Application app) { super(app); }
    public void load() {
        notifications.setValue(Resource.loading());
        RetrofitClient.api().getNotifications().enqueue(new Callback<ApiResponse<List<NotificationModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<NotificationModel>>> c, Response<ApiResponse<List<NotificationModel>>> r) {
                if (r.isSuccessful() && r.body() != null) notifications.postValue(Resource.success(r.body().data));
                else notifications.postValue(Resource.error(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.err_generic)));
            }
            @Override public void onFailure(Call<ApiResponse<List<NotificationModel>>> c, Throwable t) {
                notifications.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public void markAllRead() {
        RetrofitClient.api().markAllRead().enqueue(new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) {}
            @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) {}
        });
    }
    public LiveData<Resource<List<NotificationModel>>> getNotifications() { return notifications; }
}