package com.nexacity.app.driver;
import android.annotation.SuppressLint;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.google.android.gms.location.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.*;
public class DriverViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<List<OrderModel>>> activeOrders = new MutableLiveData<>();
    private final MutableLiveData<Resource<TaxiRide>> activeRide = new MutableLiveData<>();
    private final MutableLiveData<Map<String,Object>> stats = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isDuty = new MutableLiveData<>(false);
    private final MutableLiveData<android.location.Location> location = new MutableLiveData<>();
    private final FusedLocationProviderClient fusedClient;
    private LocationCallback locationCallback;
    private final String role;
    public DriverViewModel(@NonNull Application app) {
        super(app);
        fusedClient = LocationServices.getFusedLocationProviderClient(app);
        role = SessionManager.get(app).getRole();
    }
    @SuppressLint("MissingPermission")
    public void startLocationTracking() {
        LocationRequest req = new LocationRequest.Builder(5000)
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMinUpdateIntervalMillis(3000)
            .build();
        locationCallback = new LocationCallback() {
            @Override public void onLocationResult(@NonNull LocationResult result) {
                android.location.Location loc = result.getLastLocation();
                if (loc != null) {
                    location.postValue(loc);
                    sendLocationToServer(loc.getLatitude(), loc.getLongitude());
                }
            }
        };
        fusedClient.requestLocationUpdates(req, locationCallback, android.os.Looper.getMainLooper());
    }
    public void stopLocationTracking() {
        if (locationCallback != null) fusedClient.removeLocationUpdates(locationCallback);
    }
    private void sendLocationToServer(double lat, double lng) {
        Map<String,Double> body = new HashMap<>();
        body.put("lat", lat); body.put("lng", lng);
        RetrofitClient.api().updateDriverLocation(body).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> c, Response<Void> r) {}
            @Override public void onFailure(Call<Void> c, Throwable t) {}
        });
    }
    public void loadActiveOrders() {
        RetrofitClient.api().getCourierOrders("DELIVERING,CONFIRMED").enqueue(new Callback<ApiResponse<List<OrderModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<OrderModel>>> c, Response<ApiResponse<List<OrderModel>>> r) {
                if (r.isSuccessful() && r.body() != null) activeOrders.postValue(Resource.success(r.body().data));
                else activeOrders.postValue(Resource.error(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.err_generic)));
            }
            @Override public void onFailure(Call<ApiResponse<List<OrderModel>>> c, Throwable t) { activeOrders.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void loadActiveRide() {
        RetrofitClient.api().getDriverActiveRide().enqueue(new Callback<ApiResponse<TaxiRide>>() {
            @Override public void onResponse(Call<ApiResponse<TaxiRide>> c, Response<ApiResponse<TaxiRide>> r) {
                if (r.isSuccessful() && r.body() != null) activeRide.postValue(Resource.success(r.body().data));
            }
            @Override public void onFailure(Call<ApiResponse<TaxiRide>> c, Throwable t) {}
        });
    }
    public void updateOrderStatus(long orderId, String status) {
        RetrofitClient.api().updateCourierOrderStatus(orderId, status).enqueue(new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) { loadActiveOrders(); }
            @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) {}
        });
    }
    public void updateRideStatus(long rideId, String status) {
        RetrofitClient.api().updateRideStatus(rideId, new StatusRequest(status)).enqueue(new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) { loadActiveRide(); }
            @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) {}
        });
    }
    public void setDuty(boolean onDuty) {
        isDuty.postValue(onDuty);
        RetrofitClient.api().setDriverDuty(onDuty).enqueue(new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) {}
            @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) {}
        });
    }
    public void loadStats() {
        RetrofitClient.api().getDriverStats("today").enqueue(new Callback<ApiResponse<Object>>() {
            @Override public void onResponse(Call<ApiResponse<Object>> c, Response<ApiResponse<Object>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().data instanceof Map)
                    stats.postValue((Map<String,Object>) r.body().data);
            }
            @Override public void onFailure(Call<ApiResponse<Object>> c, Throwable t) {}
        });
    }
    public LiveData<Resource<List<OrderModel>>> getActiveOrders() { return activeOrders; }
    public LiveData<Resource<TaxiRide>> getActiveRide() { return activeRide; }
    public LiveData<Map<String,Object>> getStats() { return stats; }
    public LiveData<Boolean> getIsDuty() { return isDuty; }
    public LiveData<android.location.Location> getLocation() { return location; }
}