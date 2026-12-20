package ir.mahyarbk.arzyar;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import ir.mahyarbk.arzyar.remote.Prices.PriceItem;
import ir.mahyarbk.arzyar.remote.Prices.PriceResponse;

final class Quote {
    final String key, name, symbol, price, unit, change;
    final boolean gold;
    final double percent;
    final int tint, icon;

    Quote(PriceItem item, boolean gold) {
        this.gold = gold;
        symbol = item.getSymbol().trim().toUpperCase(Locale.ROOT);
        name = item.getName().trim().isEmpty() ? symbol : item.getName().trim();
        key = (gold ? "gold:" : "crypto:") + (symbol.isEmpty() ? name : symbol);
        unit = item.isPricedInUsDollars() ? "دلار" : "تومان";
        price = format(item.getPrice());
        percent = item.getChangePercent();
        change = String.format(Locale.US, percent == 0 ? "%.2f%%" : "%+.2f%%", percent);
        tint = percent > 0 ? 0xff70efbf : percent < 0 ? 0xffff8c9f : 0xffbecbda;
        icon = gold ? R.drawable.gold : logo(symbol);
    }

    static List<Quote> all(PriceResponse data) {
        List<Quote> quotes = new ArrayList<>();
        for (PriceItem item : data.getGoldItems()) quotes.add(new Quote(item, true));
        for (PriceItem item : data.getCryptoItems()) quotes.add(new Quote(item, false));
        return quotes;
    }

    static String format(String raw) {
        try {
            BigDecimal number = new BigDecimal(raw.replace(",", "").trim());
            NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
            format.setMaximumFractionDigits(16);
            return format.format(number);
        } catch (NumberFormatException invalid) {
            return "—";
        }
    }

    private static int logo(String symbol) {
        switch (symbol) {
            case "TRX": return R.drawable.tron;
            case "USDT": return R.drawable.usdt;
            case "TON": return R.drawable.ton;
            case "BTC": return R.drawable.coin_btc;
            case "ETH": return R.drawable.coin_eth;
            case "BNB": return R.drawable.coin_bnb;
            case "XRP": return R.drawable.coin_xrp;
            case "SOL": return R.drawable.coin_sol;
            case "DOGE": return R.drawable.coin_doge;
            case "ADA": return R.drawable.coin_ada;
            case "ICP": return R.drawable.coin_icp;
            case "AVAX": return R.drawable.coin_avax;
            case "DOT": return R.drawable.coin_dot;
            case "LINK": return R.drawable.coin_link;
            case "LTC": return R.drawable.coin_ltc;
            case "BCH": return R.drawable.coin_bch;
            case "SHIB": return R.drawable.coin_shib;
            case "UNI": return R.drawable.coin_uni;
            case "ETC": return R.drawable.coin_etc;
            case "XLM": return R.drawable.coin_xlm;
            case "NEAR": return R.drawable.coin_near;
            case "SUI": return R.drawable.coin_sui;
            case "HBAR": return R.drawable.coin_hbar;
            case "XMR": return R.drawable.coin_xmr;
            case "FIL": return R.drawable.coin_fil;
            case "ATOM": return R.drawable.coin_atom;
            case "AAVE": return R.drawable.coin_aave;
            case "PEPE": return R.drawable.coin_pepe;
            case "ARB": return R.drawable.coin_arb;
            case "POL": return R.drawable.coin_pol;
            default: return R.drawable.mark;
        }
    }
}
