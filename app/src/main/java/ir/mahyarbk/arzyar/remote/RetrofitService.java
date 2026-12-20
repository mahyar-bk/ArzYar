package ir.mahyarbk.arzyar.remote;

import retrofit2.Retrofit;

final class RetrofitService {
    static final ApiService API_SERVICE = new Retrofit.Builder()
             .client(new okhttp3.OkHttpClient.Builder()
                    .callTimeout(8, java.util.concurrent.TimeUnit.SECONDS).build())
            .baseUrl("https://app.blockp.ir/")
            .addConverterFactory(ProtoResponseBodyConverterFactory.create())
            .build()
            .create(ApiService.class);

    private RetrofitService() {}
}
