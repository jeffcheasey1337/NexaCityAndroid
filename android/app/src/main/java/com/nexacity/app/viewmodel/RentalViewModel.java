package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import retrofit2.*;
import java.util.List;
public class RentalViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<List<RentalModel>>> rentals = new MutableLiveData<>();
    private final MutableLiveData<Resource<RentalModel>> detail = new MutableLiveData<>();
    private final MutableLiveData<Boolean> bookingSuccess = new MutableLiveData<>();
    public RentalViewModel(@NonNull Application app) { super(app); }
    public void loadRentals(String type, String period, Double min, Double max, int page) {
        rentals.setValue(Resource.loading());
        RetrofitClient.api().getRentals(type, period, min, max, page).enqueue(new Callback<ApiResponse<PagedResult<RentalModel>>>() {
            @Override public void onResponse(Call<ApiResponse<PagedResult<RentalModel>>> c, Response<ApiResponse<PagedResult<RentalModel>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().data != null)
                    rentals.postValue(Resource.success(r.body().data.getItems()));
                else rentals.postValue(Resource.error(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.err_generic)));
            }
            @Override public void onFailure(Call<ApiResponse<PagedResult<RentalModel>>> c, Throwable t) { rentals.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void loadDetail(long id) {
        detail.setValue(Resource.loading());
        RetrofitClient.api().getRental(id).enqueue(new Callback<ApiResponse<RentalModel>>() {
            @Override public void onResponse(Call<ApiResponse<RentalModel>> c, Response<ApiResponse<RentalModel>> r) {
                if (r.isSuccessful() && r.body() != null) detail.postValue(Resource.success(r.body().data));
                else detail.postValue(Resource.error(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.err_generic)));
            }
            @Override public void onFailure(Call<ApiResponse<RentalModel>> c, Throwable t) { detail.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void book(long rentalId, RentalBookingRequest req) {
        RetrofitClient.api().bookRental(rentalId, req).enqueue(new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) { bookingSuccess.postValue(r.isSuccessful()); }
            @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) { bookingSuccess.postValue(false); }
        });
    }
    public LiveData<Resource<List<RentalModel>>> getRentals() { return rentals; }
    public LiveData<Resource<RentalModel>> getDetail() { return detail; }
    public LiveData<Boolean> getBookingSuccess() { return bookingSuccess; }
    public LiveData<Resource<BookingModel>> getBooking() { return new MutableLiveData<>(); }
}