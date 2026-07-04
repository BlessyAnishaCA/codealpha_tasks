import java.util.Random;

/**
 * Stock.java
 * Represents a single stock in the market.
 * Includes realistic random price fluctuation simulation.
 */
public class Stock {

    private String symbol;       // e.g. "AAPL"
    private String companyName;  // e.g. "Apple Inc."
    private double price;        // current market price
    private double openPrice;    // price at market open (today)
    private double prevClose;    // previous closing price
    private String sector;       // e.g. "Technology"

    private static final Random random = new Random();

    // ── Constructor ───────────────────────────────────────────────────
    public Stock(String symbol, String companyName, double initialPrice, String sector) {
        this.symbol      = symbol;
        this.companyName = companyName;
        this.price       = initialPrice;
        this.openPrice   = initialPrice;
        this.prevClose   = initialPrice;
        this.sector      = sector;
    }

    // ── Price Simulation ──────────────────────────────────────────────
    /**
     * Simulates realistic market price movement.
     * Uses a random walk with ±3% max change per tick.
     */
    public void simulatePriceChange() {
        prevClose = price;
        // Random percentage change between -3% and +3%
        double changePercent = (random.nextDouble() * 6.0) - 3.0;
        double change = price * (changePercent / 100.0);
        price = Math.max(1.0, price + change);  // price can't go below $1
        price = Math.round(price * 100.0) / 100.0;
    }

    // ── Computed fields ───────────────────────────────────────────────
    public double getChange()        { return price - prevClose; }
    public double getChangePercent() { return ((price - prevClose) / prevClose) * 100.0; }
    public boolean isUp()            { return price >= prevClose; }

    // ── Getters / Setters ─────────────────────────────────────────────
    public String getSymbol()      { return symbol; }
    public String getCompanyName() { return companyName; }
    public double getPrice()       { return price; }
    public double getOpenPrice()   { return openPrice; }
    public double getPrevClose()   { return prevClose; }
    public String getSector()      { return sector; }
    public void   setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return String.format("%-6s | %-25s | $%8.2f | %s | Sector: %s",
                symbol, companyName, price,
                isUp() ? "▲" : "▼",
                sector);
    }
}
