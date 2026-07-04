import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Portfolio.java
 * Manages a user's cash balance, stock holdings, and transaction history.
 * Tracks portfolio value and performance over time.
 */
public class Portfolio {

    private String            ownerName;
    private double            cashBalance;
    private double            initialCash;
    private Map<String, Integer> holdings;       // symbol → quantity owned
    private Map<String, Double>  avgBuyPrice;    // symbol → average cost per share
    private List<Transaction>    transactions;

    // ── Constructor ───────────────────────────────────────────────────
    public Portfolio(String ownerName, double startingCash) {
        this.ownerName    = ownerName;
        this.cashBalance  = startingCash;
        this.initialCash  = startingCash;
        this.holdings     = new HashMap<>();
        this.avgBuyPrice  = new HashMap<>();
        this.transactions = new ArrayList<>();
    }

    // ══════════════════════════════════════════════════════════════════
    // BUY
    // ══════════════════════════════════════════════════════════════════
    public boolean buy(Stock stock, int quantity) {
        double totalCost = stock.getPrice() * quantity;

        if (totalCost > cashBalance) {
            System.out.println("  ❌ Insufficient funds. Need $" +
                    String.format("%.2f", totalCost) +
                    ", have $" + String.format("%.2f", cashBalance));
            return false;
        }

        // Update average buy price
        String sym = stock.getSymbol();
        int currentQty = holdings.getOrDefault(sym, 0);
        double currentAvg = avgBuyPrice.getOrDefault(sym, 0.0);
        double newAvg = ((currentAvg * currentQty) + (stock.getPrice() * quantity))
                        / (currentQty + quantity);

        holdings.put(sym, currentQty + quantity);
        avgBuyPrice.put(sym, newAvg);
        cashBalance -= totalCost;

        // Record transaction
        Transaction tx = new Transaction(Transaction.Type.BUY, sym, quantity, stock.getPrice());
        transactions.add(tx);
        return true;
    }

    // ══════════════════════════════════════════════════════════════════
    // SELL
    // ══════════════════════════════════════════════════════════════════
    public boolean sell(Stock stock, int quantity) {
        String sym = stock.getSymbol();
        int owned = holdings.getOrDefault(sym, 0);

        if (owned < quantity) {
            System.out.println("  ❌ Not enough shares. You own " + owned +
                    " share(s) of " + sym + ".");
            return false;
        }

        double proceeds = stock.getPrice() * quantity;
        cashBalance += proceeds;

        int remaining = owned - quantity;
        if (remaining == 0) {
            holdings.remove(sym);
            avgBuyPrice.remove(sym);
        } else {
            holdings.put(sym, remaining);
        }

        Transaction tx = new Transaction(Transaction.Type.SELL, sym, quantity, stock.getPrice());
        transactions.add(tx);
        return true;
    }

    // ══════════════════════════════════════════════════════════════════
    // PORTFOLIO VALUE & PERFORMANCE
    // ══════════════════════════════════════════════════════════════════
    public double getStockValue(Market market) {
        double total = 0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock s = market.getStock(entry.getKey());
            if (s != null) total += s.getPrice() * entry.getValue();
        }
        return total;
    }

    public double getTotalValue(Market market) {
        return cashBalance + getStockValue(market);
    }

    public double getTotalProfitLoss(Market market) {
        return getTotalValue(market) - initialCash;
    }

    public double getProfitLossPercent(Market market) {
        return (getTotalProfitLoss(market) / initialCash) * 100.0;
    }

    // P/L for a specific holding vs average buy price
    public double getHoldingPL(String symbol, Market market) {
        Stock s = market.getStock(symbol);
        if (s == null) return 0;
        int qty = holdings.getOrDefault(symbol, 0);
        double avg = avgBuyPrice.getOrDefault(symbol, 0.0);
        return (s.getPrice() - avg) * qty;
    }

    // ── Getters ───────────────────────────────────────────────────────
    public String                 getOwnerName()    { return ownerName; }
    public double                 getCashBalance()  { return cashBalance; }
    public double                 getInitialCash()  { return initialCash; }
    public Map<String, Integer>   getHoldings()     { return holdings; }
    public Map<String, Double>    getAvgBuyPrice()  { return avgBuyPrice; }
    public List<Transaction>      getTransactions() { return transactions; }
    public int getSharesOwned(String symbol)        { return holdings.getOrDefault(symbol, 0); }
}
