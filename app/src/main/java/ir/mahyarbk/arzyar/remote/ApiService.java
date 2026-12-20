package ir.mahyarbk.arzyar.remote;

import ir.mahyarbk.arzyar.remote.Prices.PriceResponse;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("price")
    Call<PriceResponse> getData();
}
