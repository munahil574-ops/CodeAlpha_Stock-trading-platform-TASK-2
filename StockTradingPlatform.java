
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

class Stock {
    String symbol;
    String companyName;
    double currentPrice;

    Stock(String symbol, String companyName, double currentPrice) {
        this.symbol = symbol.toUpperCase();
        this.companyName = companyName;
        this.currentPrice = currentPrice;
    }

    void updatePrice(double newPrice) {
        this.currentPrice = newPrice;
    }
}

class Transaction {
    String stockSymbol;
    int quantity;
    double pricePerShare;
    String type;
    String date;

    Transaction(String stockSymbol, int quantity, double pricePerShare, String type, String date) {
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.type = type;
        this.date = date;
    }

    double getTotalValue() {
        return quantity * pricePerShare;
    }

    @Override
    public String toString() {
        return "[" + date + "] " + type + " " + quantity + " shares of " + stockSymbol + 
               " @ $" + pricePerShare + " (Total: $" + getTotalValue() + ")";
    }
}

class Portfolio {
    String userName;
    double balance;
    HashMap<String, Integer> holdings;
    ArrayList<Transaction> transactions;

    Portfolio(String userName, double initialBalance) {
        this.userName = userName;
        this.balance = initialBalance;
        this.holdings = new HashMap<>();
        this.transactions = new ArrayList<>();
    }

    boolean buyStock(Stock stock, int quantity, String date) {
        double totalCost = stock.currentPrice * quantity;
        if (balance >= totalCost) {
            balance -= totalCost;
            holdings.put(stock.symbol, holdings.getOrDefault(stock.symbol, 0) + quantity);
            transactions.add(new Transaction(stock.symbol, quantity, stock.currentPrice, "BUY", date));
            System.out.println("Bought successfully!");
            return true;
        } else {
            System.out.println("Insufficient balance!");
            return false;
        }
    }

    boolean sellStock(Stock stock, int quantity, String date) {
        int currentQty = holdings.getOrDefault(stock.symbol, 0);
        if (currentQty >= quantity) {
            double totalValue = stock.currentPrice * quantity;
            balance += totalValue;
            holdings.put(stock.symbol, currentQty - quantity);
            if (holdings.get(stock.symbol) == 0) holdings.remove(stock.symbol);
            transactions.add(new Transaction(stock.symbol, quantity, stock.currentPrice, "SELL", date));
            System.out.println("Sold successfully!");
            return true;
        } else {
            System.out.println("Not enough shares to sell!");
            return false;
        }
    }

    void displayPortfolio(ArrayList<Stock> market) {
        System.out.println("\n--- PORTFOLIO OF " + userName + " ---");
        System.out.println("Cash Balance: $" + balance);
        System.out.println("Holdings:");
        if (holdings.isEmpty()) {
            System.out.println("  No stocks held.");
        } else {
            double portfolioValue = balance;
            for (String sym : holdings.keySet()) {
                int qty = holdings.get(sym);
                Stock s = findStockInMarket(sym, market);
                double value = s != null ? s.currentPrice * qty : 0;
                portfolioValue += value;
                System.out.println("  " + sym + ": " + qty + " shares (Value: $" + value + ")");
            }
            System.out.println("Total Portfolio Value: $" + portfolioValue);
        }
    }

    void displayTransactions() {
        System.out.println("\n--- TRANSACTION HISTORY ---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            for (Transaction t : transactions) {
                System.out.println(t);
            }
        }
    }

    Stock findStockInMarket(String symbol, ArrayList<Stock> market) {
        for (Stock s : market) {
            if (s.symbol.equalsIgnoreCase(symbol)) return s;
        }
        return null;
    }
}

public class StockTradingPlatform {
    static ArrayList<Stock> market = new ArrayList<>();
    static Portfolio portfolio;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        // Initialize market with sample stocks
        market.add(new Stock("AAPL", "Apple Inc.", 175.50));
        market.add(new Stock("GOOGL", "Alphabet Inc.", 138.20));
        market.add(new Stock("MSFT", "Microsoft Corp.", 330.00));
        market.add(new Stock("TSLA", "Tesla Inc.", 240.75));
        market.add(new Stock("AMZN", "Amazon.com Inc.", 127.90));

        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        System.out.print("Enter initial balance: $");
        double balance = sc.nextDouble();
        sc.nextLine();
        portfolio = new Portfolio(name, balance);

        int choice;
        do {
            System.out.println("\n========== STOCK TRADING PLATFORM ==========");
            System.out.println("1. View Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. View Transaction History");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    displayMarket();
                    break;
                case 2:
                    buyStock();
                    break;
                case 3:
                    sellStock();
                    break;
                case 4:
                    portfolio.displayPortfolio(market);
                    break;
                case 5:
                    portfolio.displayTransactions();
                    break;
                case 6:
                    System.out.println("Thank you for trading!");
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 6);

        sc.close();
    }

    static void displayMarket() {
        System.out.println("\n--- MARKET DATA ---");
        for (Stock s : market) {
            System.out.println(s.symbol + " (" + s.companyName + ") - $" + s.currentPrice);
        }
    }

    static void buyStock() {
        displayMarket();
        System.out.print("\nEnter stock symbol to buy: ");
        String sym = sc.nextLine().toUpperCase();
        Stock stock = findStock(sym);
        if (stock != null) {
            System.out.print("Enter quantity: ");
            int qty = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = sc.nextLine();
            portfolio.buyStock(stock, qty, date);
        } else {
            System.out.println("Stock not found!");
        }
    }

    static void sellStock() {
        portfolio.displayPortfolio(market);
        System.out.print("\nEnter stock symbol to sell: ");
        String sym = sc.nextLine().toUpperCase();
        Stock stock = findStock(sym);
        if (stock != null) {
            System.out.print("Enter quantity: ");
            int qty = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = sc.nextLine();
            portfolio.sellStock(stock, qty, date);
        } else {
            System.out.println("Stock not found!");
        }
    }

    static Stock findStock(String symbol) {
        for (Stock s : market) {
            if (s.symbol.equalsIgnoreCase(symbol)) return s;
        }
        return null;
    }
}
