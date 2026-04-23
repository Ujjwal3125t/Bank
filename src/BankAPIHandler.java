import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * BankAPIHandler.java
 * ====================
 * REST API handler for all banking operations.
 * Routes requests to the appropriate BankSystem methods and returns JSON.
 * 
 * OOP Concepts: Composition (uses BankSystem), Polymorphism (HttpHandler interface)
 */
public class BankAPIHandler implements HttpHandler {

    private final BankSystem bankSystem;

    public BankAPIHandler(BankSystem bankSystem) {
        this.bankSystem = bankSystem;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Enable CORS
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

        // Handle preflight
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String response;

        try {
            switch (path) {
                case "/api/account/create":
                    response = handleCreateAccount(exchange);
                    break;
                case "/api/account/deposit":
                    response = handleDeposit(exchange);
                    break;
                case "/api/account/withdraw":
                    response = handleWithdraw(exchange);
                    break;
                case "/api/account/balance":
                    response = handleBalance(exchange);
                    break;
                case "/api/account/statement":
                    response = handleStatement(exchange);
                    break;
                case "/api/account/interest":
                    response = handleInterest(exchange);
                    break;
                case "/api/account/info":
                    response = handleAccountInfo(exchange);
                    break;
                default:
                    response = errorJson("Unknown endpoint: " + path);
            }
        } catch (Exception e) {
            response = errorJson("Server error: " + e.getMessage());
        }

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    // ──────────────────────────────────────────────
    //  CREATE ACCOUNT
    // ──────────────────────────────────────────────
    private String handleCreateAccount(HttpExchange exchange) throws IOException {
        Map<String, String> body = readBody(exchange);

        String type = body.getOrDefault("accountType", "");
        String fullName = body.getOrDefault("fullName", "").trim();
        String phone = body.getOrDefault("phone", "").trim();
        String email = body.getOrDefault("email", "").trim();
        String address = body.getOrDefault("address", "").trim();
        String depositStr = body.getOrDefault("initialDeposit", "0");

        // Validations
        if (fullName.isEmpty()) return errorJson("Full name is required.");
        if (!phone.matches("\\d{10}")) return errorJson("Phone must be exactly 10 digits.");
        if (!email.contains("@") || !email.contains(".")) return errorJson("Invalid email format.");
        if (address.isEmpty()) return errorJson("Address is required.");

        double deposit;
        try {
            deposit = Double.parseDouble(depositStr);
        } catch (NumberFormatException e) {
            return errorJson("Invalid deposit amount.");
        }

        BankAccount account;
        if ("savings".equalsIgnoreCase(type)) {
            if (deposit < 1000) return errorJson("Minimum initial deposit for Savings Account is Rs.1,000.");
            account = bankSystem.createSavingsAccount(fullName, phone, email, address, deposit);
        } else if ("current".equalsIgnoreCase(type)) {
            if (deposit < 5000) return errorJson("Minimum initial deposit for Current Account is Rs.5,000.");
            account = bankSystem.createCurrentAccount(fullName, phone, email, address, deposit);
        } else {
            return errorJson("Invalid account type. Choose 'savings' or 'current'.");
        }

        if (account == null) return errorJson("Failed to create account.");

        return new JsonHelper.JsonBuilder()
                .put("success", true)
                .put("message", "Account created successfully!")
                .put("accountNumber", account.getAccountNumber())
                .put("accountType", account.getAccountType())
                .put("fullName", account.getFullName())
                .put("balance", account.getBalance())
                .build();
    }

    // ──────────────────────────────────────────────
    //  DEPOSIT
    // ──────────────────────────────────────────────
    private String handleDeposit(HttpExchange exchange) throws IOException {
        Map<String, String> body = readBody(exchange);
        String accNo = body.getOrDefault("accountNumber", "").trim();
        String amountStr = body.getOrDefault("amount", "0");

        BankAccount account = bankSystem.findAccount(accNo);
        if (account == null) return errorJson("Account not found: " + accNo);

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            return errorJson("Invalid amount.");
        }

        if (amount <= 0) return errorJson("Deposit amount must be greater than zero.");

        // Perform deposit directly (bypass System.out prints)
        account.deposit(amount);

        return new JsonHelper.JsonBuilder()
                .put("success", true)
                .put("message", String.format("Successfully deposited Rs.%.2f", amount))
                .put("newBalance", account.getBalance())
                .put("accountNumber", account.getAccountNumber())
                .build();
    }

    // ──────────────────────────────────────────────
    //  WITHDRAW
    // ──────────────────────────────────────────────
    private String handleWithdraw(HttpExchange exchange) throws IOException {
        Map<String, String> body = readBody(exchange);
        String accNo = body.getOrDefault("accountNumber", "").trim();
        String amountStr = body.getOrDefault("amount", "0");

        BankAccount account = bankSystem.findAccount(accNo);
        if (account == null) return errorJson("Account not found: " + accNo);

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            return errorJson("Invalid amount.");
        }

        if (amount <= 0) return errorJson("Withdrawal amount must be greater than zero.");

        boolean success = account.withdraw(amount);
        if (!success) {
            return errorJson(String.format(
                "Insufficient balance. Current: Rs.%.2f, Min Required: Rs.%.2f",
                account.getBalance(), account.getMinimumBalance()));
        }

        return new JsonHelper.JsonBuilder()
                .put("success", true)
                .put("message", String.format("Successfully withdrew Rs.%.2f", amount))
                .put("newBalance", account.getBalance())
                .put("accountNumber", account.getAccountNumber())
                .build();
    }

    // ──────────────────────────────────────────────
    //  BALANCE
    // ──────────────────────────────────────────────
    private String handleBalance(HttpExchange exchange) {
        String accNo = getQueryParam(exchange, "accNo");
        if (accNo == null || accNo.isEmpty()) return errorJson("Account number is required.");

        BankAccount account = bankSystem.findAccount(accNo);
        if (account == null) return errorJson("Account not found: " + accNo);

        return new JsonHelper.JsonBuilder()
                .put("success", true)
                .put("accountNumber", account.getAccountNumber())
                .put("fullName", account.getFullName())
                .put("accountType", account.getAccountType())
                .put("balance", account.getBalance())
                .put("minimumBalance", account.getMinimumBalance())
                .put("rules", account.applyAccountRules())
                .build();
    }

    // ──────────────────────────────────────────────
    //  STATEMENT
    // ──────────────────────────────────────────────
    private String handleStatement(HttpExchange exchange) {
        String accNo = getQueryParam(exchange, "accNo");
        if (accNo == null || accNo.isEmpty()) return errorJson("Account number is required.");

        BankAccount account = bankSystem.findAccount(accNo);
        if (account == null) return errorJson("Account not found: " + accNo);

        List<String> txnList = new ArrayList<>();
        for (Transaction txn : account.getTransactionHistory()) {
            String txnJson = new JsonHelper.JsonBuilder()
                    .put("date", txn.getFormattedDate())
                    .put("type", txn.getType().toString())
                    .put("amount", txn.getAmount())
                    .put("balanceAfter", txn.getBalanceAfter())
                    .put("description", txn.getDescription())
                    .build();
            txnList.add(txnJson);
        }

        return new JsonHelper.JsonBuilder()
                .put("success", true)
                .put("accountNumber", account.getAccountNumber())
                .put("fullName", account.getFullName())
                .put("accountType", account.getAccountType())
                .put("balance", account.getBalance())
                .putRaw("transactions", JsonHelper.toJsonArray(txnList))
                .build();
    }

    // ──────────────────────────────────────────────
    //  INTEREST (Savings only)
    // ──────────────────────────────────────────────
    private String handleInterest(HttpExchange exchange) throws IOException {
        Map<String, String> body = readBody(exchange);
        String accNo = body.getOrDefault("accountNumber", "").trim();

        BankAccount account = bankSystem.findAccount(accNo);
        if (account == null) return errorJson("Account not found: " + accNo);

        if (!(account instanceof SavingsAccount)) {
            return errorJson("Interest calculation is only for Savings Accounts.");
        }

        SavingsAccount sa = (SavingsAccount) account;
        double interest = sa.calculateAndCreditInterest();

        return new JsonHelper.JsonBuilder()
                .put("success", true)
                .put("message", String.format("Interest of Rs.%.2f credited!", interest))
                .put("interestAmount", interest)
                .put("interestRate", sa.getAnnualInterestRate())
                .put("newBalance", sa.getBalance())
                .put("accountNumber", sa.getAccountNumber())
                .build();
    }

    // ──────────────────────────────────────────────
    //  ACCOUNT INFO
    // ──────────────────────────────────────────────
    private String handleAccountInfo(HttpExchange exchange) {
        String accNo = getQueryParam(exchange, "accNo");
        if (accNo == null || accNo.isEmpty()) return errorJson("Account number is required.");

        BankAccount account = bankSystem.findAccount(accNo);
        if (account == null) return errorJson("Account not found: " + accNo);

        JsonHelper.JsonBuilder builder = new JsonHelper.JsonBuilder()
                .put("success", true)
                .put("accountNumber", account.getAccountNumber())
                .put("accountType", account.getAccountType())
                .put("fullName", account.getFullName())
                .put("phone", account.getPhoneNumber())
                .put("email", account.getEmail())
                .put("address", account.getAddress())
                .put("balance", account.getBalance())
                .put("minimumBalance", account.getMinimumBalance())
                .put("rules", account.applyAccountRules());

        if (account instanceof SavingsAccount) {
            builder.put("interestRate", ((SavingsAccount) account).getAnnualInterestRate());
        }
        if (account instanceof CurrentAccount) {
            builder.put("overdraftLimit", ((CurrentAccount) account).getOverdraftLimit());
        }

        return builder.build();
    }

    // ──────────────────────────────────────────────
    //  HELPERS
    // ──────────────────────────────────────────────
    private Map<String, String> readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        String body = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                .lines().collect(Collectors.joining("\n"));
        return JsonHelper.parseJson(body);
    }

    private String getQueryParam(HttpExchange exchange, String key) {
        String query = exchange.getRequestURI().getQuery();
        if (query == null) return null;
        for (String param : query.split("&")) {
            String[] kv = param.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key)) {
                return kv[1];
            }
        }
        return null;
    }

    private String errorJson(String message) {
        return new JsonHelper.JsonBuilder()
                .put("success", false)
                .put("error", message)
                .build();
    }
}
