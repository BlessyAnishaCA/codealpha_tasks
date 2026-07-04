import java.io.*;
import java.util.*;

/**
 * StockTrader.java  — CodeAlpha Task 2: Stock Trading Platform
 * ─────────────────────────────────────────────────────────────
 * A console-based stock trading simulator featuring:
 *   • Live market data display with price simulation
 *   • Buy / Sell operations with validation
 *   • Portfolio performance tracking (P&L, %)
 *   • Transaction history
 *   • File I/O — auto-save & load portfolio
 *
 * Usage:  javac *.java && java StockTrader
 */
public class StockTrader {

    // ── Terminal colours ──────────────────────────────────────────────
    static final String RESET  = "\033[0m";
    static final String BOLD   = "\033[1m";
    static final String RED    = "\033[31m";
    static final String GREEN  = "\033[32m";
    static final String YELLOW = "\033[33m";
    static final String CYAN   = "\033[36m";
    static final String BLUE   = "\033[34m";
    static final String PURPLE = "\033[35m";
    static final String DIM    = "\033[2m";

    // ── App state ─────────────────────────────────────────────────────
    static Market    market;
    static Portfolio portfolio;
    static Scanner   sc = new Scanner(System.in);

    static final String SAVE_FILE = "portfolio.csv";
    static final double START_CASH = 100_000.00;   // $100,000 starting balance

    // ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        printBanner();
        market = new Market();
        setupUser();
        loadPortfolio();

        boolean running = true;
        while (running) {
            market.simulateMarketTick();   // prices update each menu loop
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> showMarket();
                case "2" -> buyStock();
                case "3" -> sellStock();
                case "4" -> showPortfolio();
                case "5" -> showTransactions();
                case "6" -> showPerformance();
                case "7" -> refreshPrices();
                case "8" -> { savePortfolio(); running = false; printBye(); }
                default  -> print(RED + "  Invalid option. Enter 1–8." + RESET);
            }
        }
        sc.close();
    }

    // ══════════════════════════════════════════════════════════════════
    // SETUP
    // ══════════════════════════════════════════════════════════════════

    static void setupUser() {
        System.out.print("\n  Enter your trader name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) name = "Trader";
        portfolio = new Portfolio(name, START_CASH);
        System.out.println(GREEN + "  Welcome, " + name +
                "! Starting balance: $" + String.format("%,.2f", START_CASH) + RESET);
    }

    // ══════════════════════════════════════════════════════════════════
    // BANNER & MENU
    // ══════════════════════════════════════════════════════════════════

    static void printBanner() {
        System.out.println();
        System.out.println(BOLD + CYAN +
            "  ╔══════════════════════════════════════════════════╗" + RESET);
        System.out.println(BOLD + CYAN +
            "  ║   📈 CodeAlpha Stock Trading Platform v1.0      ║" + RESET);
        System.out.println(BOLD + CYAN +
            "  ║        Simulate. Trade. Grow.                    ║" + RESET);
        System.out.println(BOLD + CYAN +
            "  ╚══════════════════════════════════════════════════╝" + RESET);
    }

    static void printMenu() {
        System.out.println();
        System.out.println(BOLD + "  ┌──────────────────────────────────┐" + RESET);
        System.out.println(BOLD + "  │           TRADING MENU           │" + RESET);
        System.out.println(BOLD + "  ├──────────────────────────────────┤" + RESET);
        System.out.println("  │  " + CYAN   + "1" + RESET + "  View Market Data              │");
        System.out.println("  │  " + GREEN  + "2" + RESET + "  Buy Stock                     │");
        System.out.println("  │  " + RED    + "3" + RESET + "  Sell Stock                    │");
        System.out.println("  │  " + YELLOW + "4" + RESET + "  View My Portfolio             │");
        System.out.println("  │  " + BLUE   + "5" + RESET + "  Transaction History           │");
        System.out.println("  │  " + PURPLE + "6" + RESET + "  Performance Report            │");
        System.out.println("  │  " + CYAN   + "7" + RESET + "  Refresh Market Prices         │");
        System.out.println("  │  " + DIM    + "8" + RESET + "  Save & Exit                   │");
        System.out.println(BOLD + "  └──────────────────────────────────┘" + RESET);
        System.out.printf ("  Cash: " + GREEN + "$%,.2f" + RESET + "  |  Enter choice: ",
                portfolio.getCashBalance());
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 1 — Show Market
    // ══════════════════════════════════════════════════════════════════

    static void showMarket() {
        System.out.println();
        System.out.println(BOLD + CYAN + "  ── LIVE MARKET DATA ──────────────────────────────────────────" + RESET);
        System.out.printf(BOLD + "  %-6s  %-26s  %10s  %8s  %7s  %-15s%n" + RESET,
                "SYMBOL", "COMPANY", "PRICE", "CHANGE", "%", "SECTOR");
        printLine('─', 80);

        for (Stock s : market.getAllStocks()) {
            String arrow  = s.isUp() ? GREEN + "▲" : RED + "▼";
            String chgClr = s.isUp() ? GREEN : RED;
            System.out.printf("  %-6s  %-26s  " + BOLD + "$%9.2f" + RESET +
                    "  %s" + chgClr + "%7.2f" + RESET + "  " +
                    chgClr + "%6.2f%%" + RESET + "  %-15s%n",
                    s.getSymbol(),
                    s.getCompanyName(),
                    s.getPrice(),
                    arrow + RESET + " ",
                    s.getChange(),
                    s.getChangePercent(),
                    s.getSector());
        }

        printLine('─', 80);
        System.out.printf("  %s Gainers: %s%d%s   %s Losers: %s%d%s%n",
                GREEN, BOLD, market.countGainers(), RESET,
                RED,   BOLD, market.countLosers(),  RESET);

        Stock topG = market.getTopGainer();
        Stock topL = market.getTopLoser();
        if (topG != null)
            System.out.printf("  Top Gainer: " + GREEN + BOLD + "%s (+%.2f%%)" + RESET + "%n",
                    topG.getSymbol(), topG.getChangePercent());
        if (topL != null)
            System.out.printf("  Top Loser : " + RED + BOLD + "%s (%.2f%%)" + RESET + "%n",
                    topL.getSymbol(), topL.getChangePercent());
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 2 — Buy Stock
    // ══════════════════════════════════════════════════════════════════

    static void buyStock() {
        showMarket();
        System.out.print("\n  Enter stock symbol to BUY (or 0 to cancel): ");
        String sym = sc.nextLine().trim().toUpperCase();
        if (sym.equals("0")) return;

        Stock stock = market.getStock(sym);
        if (stock == null) { print(RED + "  Stock '" + sym + "' not found." + RESET); return; }

        System.out.printf("  %s current price: " + BOLD + "$%.2f" + RESET + "%n",
                stock.getCompanyName(), stock.getPrice());
        System.out.printf("  Your cash: " + GREEN + "$%,.2f" + RESET + "%n",
                portfolio.getCashBalance());
        int maxCanBuy = (int)(portfolio.getCashBalance() / stock.getPrice());
        System.out.println("  Max you can buy: " + BOLD + maxCanBuy + " shares" + RESET);

        System.out.print("  Enter quantity to buy: ");
        int qty = parseQty();
        if (qty <= 0) return;

        if (portfolio.buy(stock, qty)) {
            System.out.printf(GREEN + "  ✅ Bought %d share(s) of %s @ $%.2f  |  Total: $%.2f%n" + RESET,
                    qty, sym, stock.getPrice(), stock.getPrice() * qty);
            System.out.printf("  Remaining cash: " + GREEN + "$%,.2f%n" + RESET,
                    portfolio.getCashBalance());
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 3 — Sell Stock
    // ══════════════════════════════════════════════════════════════════

    static void sellStock() {
        if (portfolio.getHoldings().isEmpty()) {
            print(RED + "  You don't own any stocks to sell." + RESET); return;
        }

        showPortfolio();
        System.out.print("\n  Enter stock symbol to SELL (or 0 to cancel): ");
        String sym = sc.nextLine().trim().toUpperCase();
        if (sym.equals("0")) return;

        Stock stock = market.getStock(sym);
        if (stock == null) { print(RED + "  Stock '" + sym + "' not found." + RESET); return; }

        int owned = portfolio.getSharesOwned(sym);
        if (owned == 0) { print(RED + "  You don't own any " + sym + " shares." + RESET); return; }

        System.out.printf("  You own: " + BOLD + "%d share(s)" + RESET +
                " of %s @ current price $%.2f%n", owned, sym, stock.getPrice());
        System.out.print("  Enter quantity to sell (max " + owned + "): ");
        int qty = parseQty();
        if (qty <= 0) return;

        if (portfolio.sell(stock, qty)) {
            System.out.printf(GREEN + "  ✅ Sold %d share(s) of %s @ $%.2f  |  Proceeds: $%.2f%n" + RESET,
                    qty, sym, stock.getPrice(), stock.getPrice() * qty);
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 4 — View Portfolio
    // ══════════════════════════════════════════════════════════════════

    static void showPortfolio() {
        System.out.println();
        System.out.println(BOLD + YELLOW +
            "  ── PORTFOLIO: " + portfolio.getOwnerName().toUpperCase() +
            " ──────────────────────────────────────────" + RESET);

        if (portfolio.getHoldings().isEmpty()) {
            System.out.println("  No holdings yet. Buy some stocks!");
        } else {
            System.out.printf(BOLD + "  %-6s  %6s  %10s  %10s  %10s  %10s%n" + RESET,
                    "SYMBOL", "SHARES", "AVG COST", "CUR PRICE", "VALUE", "P&L");
            printLine('─', 68);

            for (Map.Entry<String, Integer> e : portfolio.getHoldings().entrySet()) {
                String sym  = e.getKey();
                int    qty  = e.getValue();
                Stock  s    = market.getStock(sym);
                double avg  = portfolio.getAvgBuyPrice().getOrDefault(sym, 0.0);
                double val  = s != null ? s.getPrice() * qty : 0;
                double pl   = portfolio.getHoldingPL(sym, market);
                String plClr = pl >= 0 ? GREEN : RED;
                String plSign = pl >= 0 ? "+" : "";

                System.out.printf("  %-6s  %6d  $%9.2f  $%9.2f  $%9.2f  %s%s%.2f%s%n",
                        sym, qty, avg,
                        s != null ? s.getPrice() : 0,
                        val,
                        plClr, plSign, pl, RESET);
            }
            printLine('─', 68);
        }

        double stockVal = portfolio.getStockValue(market);
        double totalVal = portfolio.getTotalValue(market);
        double pl       = portfolio.getTotalProfitLoss(market);
        double plPct    = portfolio.getProfitLossPercent(market);
        String plClr    = pl >= 0 ? GREEN : RED;

        System.out.printf("%n  Cash Balance   : " + GREEN + "$%,.2f%n" + RESET, portfolio.getCashBalance());
        System.out.printf("  Stock Value    : " + CYAN  + "$%,.2f%n" + RESET, stockVal);
        System.out.printf("  Total Value    : " + BOLD  + "$%,.2f%n" + RESET, totalVal);
        System.out.printf("  Total P&L      : %s%s$%,.2f (%.2f%%)%s%n",
                plClr, pl >= 0 ? "+" : "", pl, plPct, RESET);
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 5 — Transaction History
    // ══════════════════════════════════════════════════════════════════

    static void showTransactions() {
        System.out.println();
        System.out.println(BOLD + BLUE + "  ── TRANSACTION HISTORY ──────────────────────────────────────" + RESET);

        List<Transaction> txs = portfolio.getTransactions();
        if (txs.isEmpty()) {
            System.out.println("  No transactions yet.");
            return;
        }

        System.out.printf(BOLD + "  %-19s  %-4s  %-6s  %6s  %10s  %12s%n" + RESET,
                "DATE/TIME", "TYPE", "SYMBOL", "QTY", "PRICE", "TOTAL");
        printLine('─', 70);

        for (Transaction tx : txs) {
            String clr = tx.getType() == Transaction.Type.BUY ? GREEN : RED;
            System.out.printf("  %-19s  %s%-4s%s  %-6s  %6d  $%9.2f  $%11.2f%n",
                    tx.getTimestamp(),
                    clr, tx.getType(), RESET,
                    tx.getSymbol(),
                    tx.getQuantity(),
                    tx.getPricePerShare(),
                    tx.getTotalValue());
        }
        printLine('─', 70);
        System.out.println("  Total transactions: " + BOLD + txs.size() + RESET);
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 6 — Performance Report
    // ══════════════════════════════════════════════════════════════════

    static void showPerformance() {
        System.out.println();
        System.out.println(BOLD + PURPLE +
            "  ╔══════════════════════════════════════════════════╗" + RESET);
        System.out.println(BOLD + PURPLE +
            "  ║          📊 PERFORMANCE REPORT                  ║" + RESET);
        System.out.println(BOLD + PURPLE +
            "  ╚══════════════════════════════════════════════════╝" + RESET);

        double startVal = portfolio.getInitialCash();
        double curVal   = portfolio.getTotalValue(market);
        double pl       = portfolio.getTotalProfitLoss(market);
        double plPct    = portfolio.getProfitLossPercent(market);
        String plClr    = pl >= 0 ? GREEN : RED;
        String plSign   = pl >= 0 ? "+" : "";

        System.out.printf("%n  Trader         : " + BOLD + "%s%n" + RESET, portfolio.getOwnerName());
        System.out.printf("  Starting Capital: $%,.2f%n", startVal);
        System.out.printf("  Current Value   : " + BOLD + "$%,.2f%n" + RESET, curVal);
        System.out.printf("  Total P&L       : %s%s$%,.2f (%s%.2f%%)%s%n",
                plClr, plSign, pl, plSign, plPct, RESET);
        System.out.printf("  Cash Available  : $%,.2f%n", portfolio.getCashBalance());
        System.out.printf("  Stock Holdings  : %d position(s)%n", portfolio.getHoldings().size());
        System.out.printf("  Transactions    : %d total%n%n", portfolio.getTransactions().size());

        // Mini performance bar
        System.out.println(BOLD + "  ── Portfolio Allocation ────────────────────────────" + RESET);
        double cashPct  = (portfolio.getCashBalance() / curVal) * 100;
        double stockPct = (portfolio.getStockValue(market) / curVal) * 100;
        int cashBar  = (int)(cashPct / 5);
        int stockBar = (int)(stockPct / 5);
        System.out.printf("  Cash   [%-20s] %.1f%%%n",
                GREEN + "█".repeat(Math.max(0, cashBar)) + RESET, cashPct);
        System.out.printf("  Stocks [%-20s] %.1f%%%n",
                CYAN + "█".repeat(Math.max(0, stockBar)) + RESET, stockPct);

        // Rating
        System.out.println();
        if      (plPct >= 20) System.out.println(GREEN + BOLD + "  🏆 Outstanding performance!" + RESET);
        else if (plPct >= 10) System.out.println(GREEN + "  📈 Great job — beating the market!" + RESET);
        else if (plPct >= 0)  System.out.println(YELLOW + "  📊 Positive returns — keep going!" + RESET);
        else if (plPct >= -10)System.out.println(YELLOW + "  ⚠️  Slightly down — hold steady." + RESET);
        else                   System.out.println(RED + "  📉 Significant loss — review strategy." + RESET);
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 7 — Refresh Prices
    // ══════════════════════════════════════════════════════════════════

    static void refreshPrices() {
        market.simulateMarketTick();
        print(GREEN + "  ✅ Market prices refreshed!" + RESET);
        showMarket();
    }

    // ══════════════════════════════════════════════════════════════════
    // FILE I/O — Save Portfolio
    // ══════════════════════════════════════════════════════════════════

    static void savePortfolio() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(SAVE_FILE))) {
            // Header
            pw.println("# CodeAlpha Stock Trading Platform — Portfolio Save File");
            pw.println("OWNER," + portfolio.getOwnerName());
            pw.println("CASH,"  + portfolio.getCashBalance());
            pw.println("INITIAL_CASH," + portfolio.getInitialCash());
            pw.println("# TRANSACTIONS");

            for (Transaction tx : portfolio.getTransactions()) {
                pw.println("TX," + tx.toCsv());
            }
            print(GREEN + "  ✅ Portfolio saved to " + SAVE_FILE + RESET);
        } catch (IOException e) {
            print(RED + "  ❌ Failed to save: " + e.getMessage() + RESET);
        }
    }

    // ── Load Portfolio from file ──────────────────────────────────────
    static void loadPortfolio() {
        File f = new File(SAVE_FILE);
        if (!f.exists()) return;

        System.out.print("\n  Found saved portfolio. Load it? (yes/no): ");
        String ans = sc.nextLine().trim();
        if (!ans.equalsIgnoreCase("yes")) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            String savedName = portfolio.getOwnerName();
            double savedCash = portfolio.getCashBalance();

            while ((line = br.readLine()) != null) {
                if (line.startsWith("#") || line.isBlank()) continue;
                String[] parts = line.split(",");

                switch (parts[0]) {
                    case "OWNER" -> savedName = parts[1];
                    case "CASH"  -> savedCash = Double.parseDouble(parts[1]);
                    case "TX" -> {
                        // Replay transactions to rebuild portfolio state
                        Transaction.Type type = Transaction.Type.valueOf(parts[1]);
                        String sym  = parts[2];
                        int    qty  = Integer.parseInt(parts[3]);
                        double price= Double.parseDouble(parts[4]);
                        Stock  stub = new Stock(sym, sym, price, "");
                        if (type == Transaction.Type.BUY)  portfolio.buy(stub, qty);
                        else                                portfolio.sell(stub, qty);
                    }
                }
            }
            print(GREEN + "  ✅ Portfolio loaded successfully!" + RESET);
        } catch (Exception e) {
            print(RED + "  ❌ Failed to load: " + e.getMessage() + RESET);
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════════════════

    static int parseQty() {
        try {
            int qty = Integer.parseInt(sc.nextLine().trim());
            if (qty <= 0) { print(RED + "  Quantity must be positive." + RESET); return 0; }
            return qty;
        } catch (NumberFormatException e) {
            print(RED + "  Invalid number." + RESET); return 0;
        }
    }

    static void print(String msg)   { System.out.println("\n" + msg); }

    static void printLine(char c, int n) {
        System.out.println("  " + String.valueOf(c).repeat(n));
    }

    static void printBye() {
        System.out.println();
        System.out.println(BOLD + GREEN + "  Portfolio saved. Thank you for trading!" + RESET);
        System.out.println(BOLD + GREEN + "  — CodeAlpha Stock Trading Platform" + RESET);
        System.out.println();
    }
}
