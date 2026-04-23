import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Transaction.java
 * ================
 * Represents a single banking transaction (Deposit or Withdrawal).
 * Each transaction records the type, amount, resulting balance, and timestamp.
 * 
 * OOP Concepts Used:
 *   - Encapsulation: All fields are private with public getters
 *   - Abstraction: Internal date formatting is hidden from external classes
 */
public class Transaction {

    // ──────────────────────────────────────────────
    //  Enum for transaction types (type-safe approach)
    // ──────────────────────────────────────────────
    public enum TransactionType {
        DEPOSIT,
        WITHDRAWAL,
        INTEREST   // For savings account interest credits
    }

    // ──────────────────────────────────────────────
    //  Private fields (Encapsulation)
    // ──────────────────────────────────────────────
    private final TransactionType type;
    private final double amount;
    private final double balanceAfter;
    private final LocalDateTime dateTime;
    private final String description;

    // Date formatter for display
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    // ──────────────────────────────────────────────
    //  Constructor
    // ──────────────────────────────────────────────
    /**
     * Creates a new Transaction record.
     *
     * @param type         The type of transaction (DEPOSIT, WITHDRAWAL, INTEREST)
     * @param amount       The transaction amount (always positive)
     * @param balanceAfter The account balance after this transaction
     * @param description  A brief description of the transaction
     */
    public Transaction(TransactionType type, double amount, double balanceAfter, String description) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.dateTime = LocalDateTime.now();
        this.description = description;
    }

    // ──────────────────────────────────────────────
    //  Getters (no setters — transactions are immutable)
    // ──────────────────────────────────────────────
    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getFormattedDate() {
        return dateTime.format(FORMATTER);
    }

    public String getDescription() {
        return description;
    }

    // ──────────────────────────────────────────────
    //  Display-friendly string representation
    // ──────────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("| %-19s | %-12s | %12.2f | %14.2f | %-25s |",
                getFormattedDate(),
                type,
                amount,
                balanceAfter,
                description);
    }
}
