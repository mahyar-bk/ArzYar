package ir.mahyarbk.arzyar.remote;

import androidx.annotation.NonNull;

import ir.mahyarbk.arzyar.remote.Prices.PriceResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiRepository {
    private static ApiRepository instance;
    private final ApiService apiService;

    private ApiRepository() {
        apiService = RetrofitService.API_SERVICE;
    }

    public static synchronized ApiRepository getInstance() {
        if (instance == null) {
            instance = new ApiRepository();
        }
        return instance;
    }

    public void getData(Request callback) {
        Call<PriceResponse> request = apiService.getData();
        request.enqueue(new Callback<PriceResponse>() {
            @Override
            public void onResponse(@NonNull Call<PriceResponse> call, @NonNull Response<PriceResponse> response) {
                PriceResponse prices = response.body();
                if (!call.isCanceled() && response.isSuccessful() && prices != null && prices.hasPrices()) {
                    callback.onSuccess(prices);
                } else {
                    callback.onFailure();
                }
            }

            @Override
            public void onFailure(@NonNull Call<PriceResponse> call, @NonNull Throwable error) {
                callback.onFailure();
            }
        });
    }
}
