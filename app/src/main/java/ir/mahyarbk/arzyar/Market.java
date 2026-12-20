package ir.mahyarbk.arzyar;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import ir.mahyarbk.arzyar.remote.ApiRepository;
import ir.mahyarbk.arzyar.remote.Request;
import ir.mahyarbk.arzyar.remote.Prices.PriceResponse;

final class Market {
    // All callers and Retrofit callbacks run on the main thread.
    private static final List<Consumer<Boolean>> waiting = new ArrayList<>();
    private static PriceResponse latest;

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("market", Context.MODE_PRIVATE);
    }

    static PriceResponse current(Context context) {
        if (latest == null) {
            String saved = prefs(context).getString("feed", "");
            try {
                latest = PriceResponse.decode(Base64.decode(saved, Base64.NO_WRAP));
            } catch (IOException | RuntimeException invalidCache) {
                prefs(context).edit().remove("feed").apply();
                latest = new PriceResponse();
            }
        }
        return latest;
    }

    static void refresh(Context context, Consumer<Boolean> callback) {
        Context app = context.getApplicationContext();
        waiting.add(callback);
        if (waiting.size() > 1) return;
        ApiRepository.getInstance().getData(new Request() {
            public void onSuccess(PriceResponse prices) {
                latest = prices;
                prefs(app).edit().putString("feed", Base64.encodeToString(
                        prices.bytes(), Base64.NO_WRAP)).apply();
                complete(true);
            }

            public void onFailure() {
                complete(false);
            }

            private void complete(boolean success) {
                List<Consumer<Boolean>> callbacks = new ArrayList<>(waiting);
                waiting.clear();
                try {
                    MarketWidget.renderAll(app);
                } finally {
                    for (Consumer<Boolean> listener : callbacks) listener.accept(success);
                }
            }
        });
    }
}
