package ir.mahyarbk.arzyar;

import android.appwidget.AppWidgetManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import ir.mahyarbk.arzyar.databinding.ActivityMainBinding;
import ir.mahyarbk.arzyar.remote.Prices.PriceResponse;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding ui;
    private QuoteAdapter adapter;
    private Set<String> favorites;
    private int tab, order, widgetId;
    private boolean loading, failed;
    private String focus;
    private final String[] sorts = {"ترتیب بازار", "بیشترین رشد", "بیشترین افت", "نام دارایی"};

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        EdgeToEdge.enable(this);
        ui = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(ui.getRoot());
        int gap = Math.round(14 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(ui.getRoot(), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left + gap, bars.top + gap, bars.right + gap, bars.bottom);
            return insets;
        });
        widgetId = getIntent().getIntExtra(MarketWidget.PICK, 0);
        focus = state == null ? getIntent().getStringExtra("focus") : null;
        favorites = new HashSet<>(Market.prefs(this).getStringSet("stars", Collections.emptySet()));
        tab = state == null ? Market.prefs(this).getInt("tab", 0) : state.getInt("tab");
        if (focus != null) tab = focus.startsWith("gold:") ? 0 : 1;
        order = Market.prefs(this).getInt("order", 0);
        adapter = new QuoteAdapter(this, favorites);
        int width = getResources().getConfiguration().screenWidthDp;
        ui.list.setLayoutManager(new GridLayoutManager(this, Math.max(1, width / 165)));
        ui.list.setAdapter(adapter);
        ui.gold.setOnClickListener(v -> choose(0));
        ui.crypto.setOnClickListener(v -> choose(1));
        ui.saved.setOnClickListener(v -> choose(2));
        ui.refresh.setOnClickListener(v -> refresh(true));
        ui.sort.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("مرتب‌سازی").setSingleChoiceItems(sorts, order, (dialog, index) -> {
                    order = index;
                    Market.prefs(this).edit().putInt("order", order).apply();
                    dialog.dismiss();
                    draw();
                    ui.list.scrollToPosition(0);
                }).show());
        ui.search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) {
                draw();
                ui.list.scrollToPosition(0);
            }
        });
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("tab", tab);
        super.onSaveInstanceState(state);
    }

    @Override protected void onStart() {
        super.onStart();
        refresh(false);
    }

    private void refresh(boolean manual) {
        if (loading) return;
        loading = true;
        failed = false;
        ui.refresh.setEnabled(false);
        ui.refresh.animate().rotationBy(360).setDuration(600).start();
        draw();
        Market.refresh(this, success -> {
            if (isDestroyed() || isFinishing()) return;
            loading = false;
            failed = !success;
            ui.refresh.setEnabled(true);
            draw();
            if (manual) Toast.makeText(this, success ? "قیمت‌ها به‌روز شدند" : "دریافت قیمت‌ها ناموفق بود",
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void choose(int index) {
        tab = index;
        Market.prefs(this).edit().putInt("tab", tab).apply();
        ui.search.setText("");
        ui.list.scrollToPosition(0);
    }

    private static String normalize(String value) {
        return value.trim().replace('ي','ی').replace('ك','ک').replace("‌","")
                .replace(" ","").toLowerCase(Locale.ROOT);
    }

    private void draw() {
        PriceResponse data = Market.current(this);
        TextView[] tabs = {ui.gold, ui.crypto, ui.saved};
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setBackgroundResource(i == tab ? R.drawable.active : 0);
            tabs[i].setTextColor(i == tab ? 0xff0a2931 : 0xffbacbd9);
            tabs[i].setSelected(i == tab);
        }
        String time = data.getDate() + "  " + data.getTime();
        String status = failed ? "دریافت ناموفق" : loading ? "در حال دریافت…" : "آخرین قیمت";
        if (data.hasPrices()) status = (failed ? "ذخیره‌شده" : loading ? "در حال نوسازی" : "آخرین قیمت") + "  " + time;
        ui.status.setText(status);
        ui.sort.setText(sorts[order]);
        String query = normalize(ui.search.getText().toString());
        List<Quote> visible = adapter.items;
        visible.clear();
        int rising = 0, falling = 0;
        for (Quote q : Quote.all(data)) {
            boolean inTab = tab == 2 ? favorites.contains(q.key) : q.gold == (tab == 0);
            if (!inTab || !normalize(q.name + " " + q.symbol).contains(query)) continue;
            visible.add(q);
            if (q.percent > 0) rising++;
            if (q.percent < 0) falling++;
        }
        Comparator<Quote> change = Comparator.comparingDouble(q -> q.percent);
        if (order == 1) visible.sort(change.reversed());
        if (order == 2) visible.sort(change);
        if (order == 3) visible.sort(Comparator.comparing(q -> q.name, java.text.Collator.getInstance(new Locale("fa"))));
        adapter.notifyDataSetChanged();
        ui.summary.setText(widgetId > 0 ? "برای ویجت یک دارایی را انتخاب کنید" :
                visible.size() + " دارایی     •     " + rising + " صعودی     •     " + falling + " نزولی");
        boolean firstLoad = loading && !data.hasPrices();
        ui.loading.setVisibility(firstLoad ? View.VISIBLE : View.GONE);
        ui.empty.setVisibility(!firstLoad && visible.isEmpty() ? View.VISIBLE : View.GONE);
        String empty = "در این بخش نتیجه‌ای پیدا نشد";
        if (!data.hasPrices()) empty = "قیمت‌ها دریافت نشدند. برای تلاش دوباره لمس کنید.";
        else if (tab == 2 && query.isEmpty()) empty = "برای ساخت فهرست منتخب‌ها، ستارهٔ روی کارت را بزنید.";
        ui.empty.setText(empty);
        ui.empty.setOnClickListener(!data.hasPrices() ? v -> refresh(true) : null);
        if (focus != null) {
            for (int i = 0; i < visible.size(); i++) {
                if (visible.get(i).key.equals(focus)) {
                    ui.list.scrollToPosition(i);
                    focus = null;
                    break;
                }
            }
        }
    }

    void toggle(Quote quote) {
        if (!favorites.add(quote.key)) favorites.remove(quote.key);
        Market.prefs(this).edit().putStringSet("stars", new HashSet<>(favorites)).apply();
        draw();
    }

    void select(Quote quote) {
        if (widgetId > 0) {
            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            for (int id : manager.getAppWidgetIds(new ComponentName(this, MarketWidget.class))) {
                if (id == widgetId) MarketWidget.assign(this, id, quote.key);
            }
            finish();
            return;
        }
        String text = quote.name + "  " + quote.price + " " + quote.unit + "  " + quote.change;
        String[] options = {"افزودن ویجت", favorites.contains(quote.key) ? "حذف از منتخب‌ها" : "افزودن به منتخب‌ها",
                "کپی قیمت", "اشتراک‌گذاری"};
        new MaterialAlertDialogBuilder(this).setTitle(quote.name + "   " + quote.price + " " + quote.unit)
                .setItems(options, (dialog, action) -> {
                    switch (action) {
                        case 0:
                            MarketWidget.pin(this, quote);
                            break;
                        case 1:
                            toggle(quote);
                            break;
                        case 2:
                            getSystemService(ClipboardManager.class).setPrimaryClip(
                                    ClipData.newPlainText(quote.name, quote.price));
                            Toast.makeText(this, "قیمت کپی شد", Toast.LENGTH_SHORT).show();
                            break;
                        case 3:
                            Intent share = new Intent(Intent.ACTION_SEND).setType("text/plain")
                                    .putExtra(Intent.EXTRA_TEXT, text);
                            startActivity(Intent.createChooser(share, "ارسال قیمت"));
                            break;
                    }
                }).show();
    }
}
