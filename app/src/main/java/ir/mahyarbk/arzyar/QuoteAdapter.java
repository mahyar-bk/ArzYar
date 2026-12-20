package ir.mahyarbk.arzyar;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.util.TypedValue;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import ir.mahyarbk.arzyar.databinding.QuoteCardBinding;

final class QuoteAdapter extends RecyclerView.Adapter<QuoteAdapter.Holder> {
    final List<Quote> items = new ArrayList<>();
    private final MainActivity screen;
    private final Set<String> favorites;

    QuoteAdapter(MainActivity screen, Set<String> favorites) {
        this.screen = screen;
        this.favorites = favorites;
    }

    static class Holder extends RecyclerView.ViewHolder {
        final QuoteCardBinding card;

        Holder(QuoteCardBinding card) {
            super(card.getRoot());
            this.card = card;
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    card.price, 11, 21, 1, TypedValue.COMPLEX_UNIT_SP);
        }
    }

    @Override public Holder onCreateViewHolder(ViewGroup parent, int type) {
        return new Holder(QuoteCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public int getItemCount() {
        return items.size();
    }

    @Override public void onBindViewHolder(Holder holder, int position) {
        Quote q = items.get(position);
        QuoteCardBinding card = holder.card;
        card.name.setText(q.name);
        card.icon.setImageResource(q.icon);
        card.symbol.setText(q.gold ? "" : q.symbol);
        card.price.setText(q.price);
        card.unit.setText(q.unit);
        card.change.setText(q.change);
        card.change.setTextColor(q.tint);
        boolean saved = favorites.contains(q.key);
        card.star.setText(saved ? "★" : "☆");
        card.star.setTextColor(saved ? 0xffffcf73 : 0xff9db3c7);
        card.star.setContentDescription((saved ? "حذف از منتخب‌ها " : "افزودن به منتخب‌ها ") + q.name);
        card.star.setOnClickListener(v -> screen.toggle(q));
        holder.itemView.setOnClickListener(v -> screen.select(q));
        holder.itemView.setOnLongClickListener(v -> {
            screen.select(q);
            return true;
        });
    }
}
