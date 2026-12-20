package ir.mahyarbk.arzyar.remote;

import ir.mahyarbk.arzyar.remote.Prices.PriceResponse;

public interface Request {
    void onSuccess(PriceResponse response);
    void onFailure();
}
