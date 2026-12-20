package ir.mahyarbk.arzyar.remote.Prices;

import com.google.protobuf.CodedInputStream;
import java.io.IOException;

public class PriceItem {
    private String symbol = "";
    private String name = "";
    private String price = "";
    private String currency = "";
    private double changePercent = 0.0;

    public PriceItem() {}

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public String getPrice() {
        return price;
    }

    public boolean isPricedInUsDollars() {
        return "USD".equalsIgnoreCase(currency);
    }

    public double getChangePercent() {
        return changePercent;
    }

    static PriceItem parseFrom(CodedInputStream input) throws IOException {
        PriceItem item = new PriceItem();
        while (true) {
            int tag = input.readTag();
            if (tag == 0) break;
            switch (tag) {
                case 10: // 1 << 3 | 2
                    item.symbol = input.readString();
                    break;
                case 18: // 2 << 3 | 2
                    item.name = input.readString();
                    break;
                case 26: // 3 << 3 | 2
                    item.price = input.readString();
                    break;
                case 34: // 4 << 3 | 2
                    item.currency = input.readString();
                    break;
                case 49: // 6 << 3 | 1
                    item.changePercent = input.readDouble();
                    break;
                default:
                    input.skipField(tag);
                    break;
            }
        }
        return item;
    }
}
