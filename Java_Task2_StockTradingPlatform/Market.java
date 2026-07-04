import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Market.java
 * Manages all stocks available for trading.
 * Simulates live market with price fluctuations.
 */
public class Market {

    private Map<String, Stock> stocks = new HashMap<>();

    // ── Constructor — pre-load realistic stocks ───────────────────────
    public Market() {
        addStock(new Stock("AAPL",  "Apple Inc.",              182.50, "Technology"));
        addStock(new Stock("GOOGL", "Alphabet Inc.",           140.30, "Technology"));
        addStock(new Stock("MSFT",  "Microsoft Corporation",   378.90, "Technology"));
        addStock(new Stock("AMZN",  "Amazon.com Inc.",         178.25, "E-Commerce"));
        addStock(new Stock("TSLA",  "Tesla Inc.",              245.60, "Automotive"));
        addStock(new Stock("META",  "Meta Platforms Inc.",     505.10, "Social Media"));
        addStock(new Stock("NVDA",  "NVIDIA Corporation",      875.40, "Semiconductors"));
        addStock(new Stock("NFLX",  "Netflix Inc.",            628.00, "Entertainment"));
        addStock(new Stock("RELIANCE","Reliance Industries",   2850.00,"Conglomerate"));
        addStock(new Stock("TCS",   "Tata Consultancy Svcs",  3920.00,"IT Services"));
    }

    private void addStock(Stock s) {
        stocks.put(s.getSymbol(), s);
    }

    // ── Get a stock by symbol ─────────────────────────────────────────
    public Stock getStock(String symbol) {
        return stocks.get(symbol.toUpperCase());
    }

    // ── Get all stocks ────────────────────────────────────────────────
    public List<Stock> getAllStocks() {
        List<Stock> list = new ArrayList<>(stocks.values());
        list.sort((a, b) -> a.getSymbol().compareTo(b.getSymbol()));
        return list;
    }

    // ── Simulate one market tick — all prices change ──────────────────
    public void simulateMarketTick() {
        for (Stock s : stocks.values()) {
            s.simulatePriceChange();
        }
    }

    // ── Market summary stats ──────────────────────────────────────────
    public long countGainers() {
        return stocks.values().stream().filter(Stock::isUp).count();
    }

    public long countLosers() {
        return stocks.values().stream().filter(s -> !s.isUp()).count();
    }

    public Stock getTopGainer() {
        return stocks.values().stream()
                .max((a, b) -> Double.compare(a.getChangePercent(), b.getChangePercent()))
                .orElse(null);
    }

    public Stock getTopLoser() {
        return stocks.values().stream()
                .min((a, b) -> Double.compare(a.getChangePercent(), b.getChangePercent()))
                .orElse(null);
    }
}
