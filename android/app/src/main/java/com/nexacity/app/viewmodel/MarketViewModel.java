package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.db.entity.FavoriteEntity;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.List;
public class MarketViewModel extends AndroidViewModel {
    private final NexaCityDatabase db;
    private final MutableLiveData<Resource<List<ProductModel>>> products = new MutableLiveData<>();
    private final MutableLiveData<Resource<ProductModel>> detail = new MutableLiveData<>();
    public MarketViewModel(@NonNull Application app) { super(app); db = NexaCityDatabase.get(app); }
    public void loadProducts(Long categoryId, String q, String sort, Double minPrice, int page) {
        products.setValue(Resource.loading());
        String cat = categoryId != null ? String.valueOf(categoryId) : null;
        RetrofitClient.api().getProducts(cat, q, null, sort, page)
            .enqueue(new Callback<ApiResponse<List<ProductModel>>>() {
                @Override public void onResponse(Call<ApiResponse<List<ProductModel>>> c, Response<ApiResponse<List<ProductModel>>> r) {
                    if (r.isSuccessful() && r.body() != null) products.postValue(Resource.success(r.body().data));
                    else products.postValue(Resource.error(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.err_generic)));
                }
                @Override public void onFailure(Call<ApiResponse<List<ProductModel>>> c, Throwable t) { products.postValue(Resource.error(t.getMessage())); }
            });
    }
    public void loadProduct(long productId) {
        detail.setValue(Resource.loading());
        RetrofitClient.api().getProduct(productId).enqueue(new Callback<ApiResponse<ProductModel>>() {
            @Override public void onResponse(Call<ApiResponse<ProductModel>> c, Response<ApiResponse<ProductModel>> r) {
                if (r.isSuccessful() && r.body() != null) detail.postValue(Resource.success(r.body().data));
                else detail.postValue(Resource.error(com.nexacity.app.utils.Str.s(com.nexacity.app.R.string.err_generic)));
            }
            @Override public void onFailure(Call<ApiResponse<ProductModel>> c, Throwable t) { detail.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void loadCategories() {}
    public void addToCart(long productId, double price) {
        long uid = SessionManager.get(getApplication()).getUserId();
        new Thread(() -> {
            com.nexacity.app.db.entity.CartEntity existing = db.cartDao().getItem(uid, productId);
            if (existing != null) { db.cartDao().setQty(existing.id, existing.quantity + 1); }
            else {
                com.nexacity.app.db.entity.CartEntity item = new com.nexacity.app.db.entity.CartEntity();
                item.userId = uid; item.productId = productId; item.price = price;
                item.unitPrice = price; item.quantity = 1; item.addedAt = System.currentTimeMillis();
                db.cartDao().insert(item);
            }
        }).start();
    }
    public void toggleFavorite(long productId, boolean isFav) {
        long uid = SessionManager.get(getApplication()).getUserId();
        new Thread(() -> {
            if (isFav) { db.favoriteDao().remove(uid, "PRODUCT", productId); }
            else {
                FavoriteEntity fav = new FavoriteEntity();
                fav.userId = uid; fav.targetType = "PRODUCT"; fav.targetId = productId;
                fav.addedAt = System.currentTimeMillis();
                db.favoriteDao().add(fav);
            }
        }).start();
    }
    public LiveData<Integer> getCartCount() { return db.cartDao().getCount(SessionManager.get(getApplication()).getUserId()); }
    public LiveData<Resource<List<ProductModel>>> getProducts() { return products; }
    public LiveData<Resource<ProductModel>> getDetail() { return detail; }
    public LiveData<Resource<List<Object>>> getCategories() { return new MutableLiveData<>(); }
}