package ir.mahyarbk.arzyar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;
import android.widget.Toast;
import java.util.List;
import java.util.UUID;
import ir.mahyarbk.arzyar.remote.Prices.PriceResponse;

public class MarketWidget extends AppWidgetProvider {
    static final String PICK = "widgetId";

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        renderAll(context);
        PendingResult result = goAsync();
        Market.refresh(context, success -> result.finish());
    }

    @Override public void onDeleted(Context context, int[] ids) {
        for (int id : ids) Market.prefs(context).edit().remove("widget:" + id).apply();
    }

    @Override public void onRestored(Context context, int[] oldIds, int[] newIds) {
        for (int i = 0; i < oldIds.length; i++) {
            String key = Market.prefs(context).getString("widget:" + oldIds[i], "");
            Market.prefs(context).edit().remove("widget:" + oldIds[i])
                    .putString("widget:" + newIds[i], key).apply();
        }
    }

    static void assign(Context context, int id, String key) {
        if (id <= 0 || key == null) return;
        Market.prefs(context).edit().putString("widget:" + id, key).apply();
        renderAll(context);
    }

    static void renderAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, MarketWidget.class));
        if (ids.length == 0) return;
        PriceResponse data = Market.current(context);
        List<Quote> quotes = Quote.all(data);
        for (int id : ids) {
            String key = Market.prefs(context).getString("widget:" + id, "");
            Quote selected = null;
            for (Quote q : quotes) {
                if (q.key.equals(key)) {
                    selected = q;
                    break;
                }
            }
            RemoteViews views = build(context, selected, data);
            Intent open = new Intent(context, MainActivity.class);
            if (selected == null) open.putExtra(PICK, id);
            else open.putExtra("focus", selected.key);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            views.setOnClickPendingIntent(R.id.surface, PendingIntent.getActivity(context, id,
                    open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
            manager.updateAppWidget(id, views);
        }
    }

    private static RemoteViews build(Context context, Quote q, PriceResponse data) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_price);
        if (q == null) return views;
        views.setImageViewResource(R.id.logo, q.icon);
        views.setTextViewText(R.id.asset, q.name + (q.gold ? "" : "  " + q.symbol));
        views.setTextViewText(R.id.value, q.price + " " + q.unit);
        views.setTextViewText(R.id.delta, q.change);
        views.setTextColor(R.id.delta, q.tint);
        views.setTextViewText(R.id.stamp, data.getTime());
        return views;
    }

    static void pin(Context context, Quote quote) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        if (Build.VERSION.SDK_INT >= 26 && manager.isRequestPinAppWidgetSupported()) {
            Intent intent = new Intent(context, PinResult.class)
                    .setData(Uri.parse("arzyar://pin/" + UUID.randomUUID()))
                    .putExtra("key", quote.key);
            // The launcher adds its newly allocated widget ID to this explicit callback.
            int flags = PendingIntent.FLAG_ONE_SHOT;
            if (Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
            PendingIntent callback = PendingIntent.getBroadcast(context, 0, intent, flags);
            Bundle options = new Bundle();
            options.putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW,
                    build(context, quote, Market.current(context)));
            try {
                if (manager.requestPinAppWidget(new ComponentName(context, MarketWidget.class),
                        options, callback)) return;
            } catch (IllegalStateException | SecurityException unavailable) {
                // Some launchers only support adding from the home screen.
            }
            callback.cancel();
        }
        Toast.makeText(context, "از منوی ویجت‌های گوشی، ارزیار را اضافه کنید. سپس ویجت را لمس و دارایی را انتخاب کنید.", Toast.LENGTH_LONG).show();
    }
}
