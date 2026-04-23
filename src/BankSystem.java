import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * BankSystem.java
 * ================
 * Core banking engine that manages all accounts.
 * Uses HashMap for O(1) account lookup by account number.
 * 
 * OOP Concepts: Encapsulation, Composition (has-a relationship with accounts)
 */
public class BankSystem {

    // HashMap to store all accounts (key: account number, value: account object)
    private final Map<String, BankAccount> accounts;
    private final Random random;
    private static final String BANK_NAME = "NATIONAL DIGITAL BANK OF INDIA";

    // Account number prefix and counter for uniqueness
    private int accountCounter;

    public BankSystem() {
        this.accounts = new HashMap<>();
        this.random = new Random();
        this.accountCounter = 1000;
    }

    /**
     * Generates a unique 10-digit account number.
     * Format: NDBI + 6 digits (e.g., NDBI001001)
     */
    public String generateAccountNumber() {
        accountCounter++;
        return String.format("NDBI%06d", accountCounter);
    }

    /**
     * Creates a new Savings Account.
     */
    public BankAccount createSavingsAccount(String fullName, String phone,
                                            String email, String address, double initialDeposit) {
        if (initialDeposit < 1000) {
            System.out.println("\n  Error: Minimum initial deposit for Savings Account is Rs1000.");
            return null;
        }
        String accNum = generateAccountNumber();
        SavingsAccount account = new SavingsAccount(accNum, fullName, phone, email, address, initialDeposit);
        accounts.put(accNum, account);
        return account;
    }

    /**
     * Creates a new Current Account.
     */
    public BankAccount createCurrentAccount(String fullName, String phone,
                                            String email, String address, double initialDeposit) {
        if (initialDeposit < 5000) {
            System.out.println("\n  Error: Minimum initial deposit for Current Account is Rs5000.");
            return null;
        }
        String accNum = generateAccountNumber();
        CurrentAccount account = new CurrentAccount(accNum, fullName, phone, email, address, initialDeposit);
        accounts.put(accNum, account);
        return account;
    }

    /**
     * Finds an account by account number.
     */
    public BankAccount findAccount(String accountNumber) {
        return accounts.get(accountNumber.toUpperCase().trim());
    }

    /**
     * Returns the total number of accounts.
     */
    public int getTotalAccounts() {
        return accounts.size();
    }

    /**
     * Returns the bank name.
     */
    public String getBankName() {
        return BANK_NAME;
    }

    /**
     * Returns all accounts (for admin purposes).
     */
    public Map<String, BankAccount> getAllAccounts() {
        return accounts;
    }

    /**
     * Calculates interest for all savings accounts.
     */
    public void applyInterestToAllSavings() {
        int count = 0;
        for (BankAccount acc : accounts.values()) {
            if (acc instanceof SavingsAccount) {
                ((SavingsAccount) acc).calculateAndCreditInterest();
                count++;
            }
        }
        System.out.printf("\n  Interest applied to %d savings account(s).%n", count);
    }
}
