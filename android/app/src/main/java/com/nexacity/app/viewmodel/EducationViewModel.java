package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import retrofit2.*;
import java.util.List;
public class EducationViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<List<CourseModel>>> courses = new MutableLiveData<>();
    private final MutableLiveData<Resource<CourseModel>> detail = new MutableLiveData<>();
    private final MutableLiveData<Boolean> enrolled = new MutableLiveData<>();
    public EducationViewModel(@NonNull Application app) { super(app); }
    public void loadCourses(String category, String level, int page) {
        courses.setValue(Resource.loading());
        RetrofitClient.api().getCourses(category).enqueue(new Callback<ApiResponse<List<CourseModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<CourseModel>>> c, Response<ApiResponse<List<CourseModel>>> r) {
                if (r.isSuccessful() && r.body() != null) courses.postValue(Resource.success(r.body().data));
                else courses.postValue(Resource.error(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.err_generic)));
            }
            @Override public void onFailure(Call<ApiResponse<List<CourseModel>>> c, Throwable t) { courses.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void loadCourse(long id) {
        detail.setValue(Resource.loading());
        RetrofitClient.api().getCourse(id).enqueue(new Callback<ApiResponse<CourseModel>>() {
            @Override public void onResponse(Call<ApiResponse<CourseModel>> c, Response<ApiResponse<CourseModel>> r) {
                if (r.isSuccessful() && r.body() != null) detail.postValue(Resource.success(r.body().data));
                else detail.postValue(Resource.error(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.err_generic)));
            }
            @Override public void onFailure(Call<ApiResponse<CourseModel>> c, Throwable t) { detail.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void enroll(long courseId) {
        RetrofitClient.api().enrollCourse(courseId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) {
                enrolled.postValue(r.isSuccessful());
            }
            @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) { enrolled.postValue(false); }
        });
    }
    public LiveData<Resource<List<CourseModel>>> getCourses() { return courses; }
    public LiveData<Resource<CourseModel>> getDetail() { return detail; }
    public LiveData<Boolean> getEnrolled() { return enrolled; }
}