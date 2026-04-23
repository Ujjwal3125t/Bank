import java.util.ArrayList;
import java.util.List;

/**
 * BankAccount.java (Abstract Base Class)
 * =======================================
 * This is the base class for all account types in the banking system.
 * 
 * OOP Concepts Used:
 *   - Abstraction:    Abstract class with abstract methods (getAccountType, applyAccountRules)
 *   - Encapsulation:  All fields are private/protected with controlled access
 *   - Polymorphism:   Subclasses override abstract methods for specific behavior
 *   - Inheritance:    SavingsAccount and CurrentAccount extend this class
 */
public abstract class BankAccount {

    // ──────────────────────────────────────────────
    //  Private fields (Encapsulation)
    // ──────────────────────────────────────────────
    private final String accountNumber;
    private final String fullName;
    private String phoneNumber;
    private String email;
    private String address;
    private double balance;

    // Transaction history stored as ArrayList
    private final List<Transaction> transactionHistory;

    // ──────────────────────────────────────────────
    //  Constructor
    // ──────────────────────────────────────────────
    /**
     * Creates a new BankAccount with the provided details.
     *
     * @param accountNumber Unique auto-generated account number
     * @param fullName      Full name of the account holder
     * @param phoneNumber   Contact phone number
     * @param email         Email address
     * @param address       Residential address
     * @param initialDeposit Initial deposit amount
     */
    public BankAccount(String accountNumber, String fullName, String phoneNumber,
                       String email, String address, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.balance = initialDeposit;
        this.transactionHistory = new ArrayList<>();

        // Record the initial deposit as the first transaction
        if (initialDeposit > 0) {
            transactionHistory.add(new Transaction(
                    Transaction.TransactionType.DEPOSIT,
                    initialDeposit,
                    balance,
                    "Initial Deposit"
            ));
        }
    }

    // ──────────────────────────────────────────────
    //  Abstract methods (Abstraction + Polymorphism)
    // ──────────────────────────────────────────────

    /** Returns the type of account (e.g., "Savings", "Current") */
    public abstract String getAccountType();

    /** Applies account-specific rules (e.g., minimum balance, interest) */
    public abstract String applyAccountRules();

    /** Returns the minimum balance required for this account type */
    public abstract double getMinimumBalance();

    // ──────────────────────────────────────────────
    //  Deposit Operation
    // ──────────────────────────────────────────────
    /**
     * Deposits money into the account.
     *
     * @param amount The amount to deposit (must be positive)
     * @return true if deposit was successful, false otherwise
     */
    public boolean deposit(double amount) {
        // Validation: amount must be positive
        if (amount <= 0) {
            System.out.println("\n  ❌ Error: Deposit amount must be greater than zero.");
            return false;
        }

        balance += amount;

        // Record the transaction
        transactionHistory.add(new Transaction(
                Transaction.TransactionType.DEPOSIT,
                amount,
                balance,
                "Cash Deposit"
        ));

        System.out.printf("\n  ✅ Successfully deposited ₹%.2f%n", amount);
        System.out.printf("  💰 New Balance: ₹%.2f%n", balance);
        return true;
    }

    // ──────────────────────────────────────────────
    //  Withdrawal Operation
    // ──────────────────────────────────────────────
    /**
     * Withdraws money from the account with balance validation.
     *
     * @param amount The amount to withdraw (must be positive and <= available balance)
     * @return true if withdrawal was successful, false otherwise
     */
    public boolean withdraw(double amount) {
        // Validation: amount must be positive
        if (amount <= 0) {
            System.out.println("\n  ❌ Error: Withdrawal amount must be greater than zero.");
            return false;
        }

        // Validation: sufficient balance check (respecting minimum balance)
        double availableBalance = balance - getMinimumBalance();
        if (amount > availableBalance) {
            System.out.println("\n  ❌ Error: Insufficient balance!");
            System.out.printf("  💰 Current Balance: ₹%.2f%n", balance);
            System.out.printf("  🔒 Minimum Balance Required: ₹%.2f%n", getMinimumBalance());
            System.out.printf("  📤 Available for Withdrawal: ₹%.2f%n", availableBalance);
            return false;
        }

        balance -= amount;

        // Record the transaction
        transactionHistory.add(new Transaction(
                Transaction.TransactionType.WITHDRAWAL,
                amount,
                balance,
                "Cash Withdrawal"
        ));

        System.out.printf("\n  ✅ Successfully withdrew ₹%.2f%n", amount);
        System.out.printf("  💰 Remaining Balance: ₹%.2f%n", balance);
        return true;
    }

    // ──────────────────────────────────────────────
    //  Balance Inquiry
    // ──────────────────────────────────────────────
    public double getBalance() {
        return balance;
    }

    // Protected setter for subclasses (e.g., interest calculation)
    protected void setBalance(double balance) {
        this.balance = balance;
    }

    // ──────────────────────────────────────────────
    //  Transaction History
    // ──────────────────────────────────────────────
    public List<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    /**
     * Adds a transaction record (used by subclasses for special transactions like interest).
     */
    protected void addTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }

    // ──────────────────────────────────────────────
    //  Print Bank Statement
    // ──────────────────────────────────────────────
    public void printStatement() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                     B A N K   S T A T E M E N T                                     ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════════════════════════════════════════╣");
        System.out.printf("║  Account Holder : %-80s ║%n", fullName);
        System.out.printf("║  Account Number : %-80s ║%n", accountNumber);
        System.out.printf("║  Account Type   : %-80s ║%n", getAccountType());
        System.out.printf("║  Current Balance: ₹%-79.2f ║%n", balance);
        System.out.println("╠══════════════════════════════════════════════════════════════════════════════════════════════════════╣");

        if (transactionHistory.isEmpty()) {
            System.out.println("║                                    No transactions found.                                          ║");
        } else {
            System.out.println("║                                                                                                    ║");
            System.out.printf("║  %-19s   %-12s   %12s   %14s   %-25s ║%n",
                    "Date & Time", "Type", "Amount (₹)", "Balance (₹)", "Description");
            System.out.println("║  ─────────────────────────────────────────────────────────────────────────────────────────────────  ║");

            for (Transaction txn : transactionHistory) {
                System.out.printf("║  %-19s   %-12s   %12.2f   %14.2f   %-25s ║%n",
                        txn.getFormattedDate(),
                        txn.getType(),
                        txn.getAmount(),
                        txn.getBalanceAfter(),
                        txn.getDescription());
            }
        }

        System.out.println("╚══════════════════════════════════════════════════════════════════════════════════════════════════════╝");
    }

    // ──────────────────────────────────────────────
    //  Display Account Information
    // ──────────────────────────────────────────────
    public void displayAccountInfo() {
        System.out.println("\n┌──────────────────────────────────────────────┐");
        System.out.println("│           ACCOUNT INFORMATION                │");
        System.out.println("├──────────────────────────────────────────────┤");
        System.out.printf("│  Account Number : %-26s │%n", accountNumber);
        System.out.printf("│  Account Type   : %-26s │%n", getAccountType());
        System.out.printf("│  Full Name      : %-26s │%n", fullName);
        System.out.printf("│  Phone Number   : %-26s │%n", phoneNumber);
        System.out.printf("│  Email          : %-26s │%n", email);
        System.out.printf("│  Address        : %-26s │%n", address);
        System.out.printf("│  Balance        : ₹%-25.2f │%n", balance);
        System.out.printf("│  %-44s │%n", applyAccountRules());
        System.out.println("└──────────────────────────────────────────────┘");
    }

    // ──────────────────────────────────────────────
    //  Getters
    // ──────────────────────────────────────────────
    public String getAccountNumber() {
        return accountNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }
}
