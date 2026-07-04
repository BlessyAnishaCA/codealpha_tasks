import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Transaction.java
 * Records a single buy or sell operation with full details.
 */
public class Transaction {

    public enum Type { BUY, SELL }

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Type          type;
    private String        symbol;
    private int           quantity;
    private double        pricePerShare;
    private double        totalValue;
    private LocalDateTime timestamp;

    // ── Constructor ───────────────────────────────────────────────────
    public Transaction(Type type, String symbol, int quantity, double pricePerShare) {
        this.type          = type;
        this.symbol        = symbol;
        this.quantity      = quantity;
        this.pricePerShare = pricePerShare;
        this.totalValue    = quantity * pricePerShare;
        this.timestamp     = LocalDateTime.now();
    }

    // ── Getters ───────────────────────────────────────────────────────
    public Type   getType()          { return type; }
    public String getSymbol()        { return symbol; }
    public int    getQuantity()      { return quantity; }
    public double getPricePerShare() { return pricePerShare; }
    public double getTotalValue()    { return totalValue; }
    public String getTimestamp()     { return timestamp.format(FMT); }

    @Override
    public String toString() {
        return String.format("[%s] %-4s | %-6s | Qty: %4d | Price: $%8.2f | Total: $%10.2f",
                getTimestamp(),
                type.name(),
                symbol,
                quantity,
                pricePerShare,
                totalValue);
    }

    // ── For file I/O — CSV format ─────────────────────────────────────
    public String toCsv() {
        return String.join(",",
                type.name(),
                symbol,
                String.valueOf(quantity),
                String.format("%.2f", pricePerShare),
                String.format("%.2f", totalValue),
                getTimestamp()
        );
    }
}
