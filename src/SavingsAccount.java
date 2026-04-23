/**
 * SavingsAccount.java (Derived Class)
 * =====================================
 * Extends BankAccount to provide savings-specific features:
 *   - Annual interest rate (4% default)
 *   - Interest calculation and crediting
 *   - Minimum balance of ₹1,000
 * 
 * OOP Concepts Used:
 *   - Inheritance:   Extends BankAccount
 *   - Polymorphism:  Overrides getAccountType(), applyAccountRules(), getMinimumBalance()
 *   - Encapsulation: Private interest rate field
 */
public class SavingsAccount extends BankAccount {

    // ──────────────────────────────────────────────
    //  Private fields specific to Savings Account
    // ──────────────────────────────────────────────
    private double annualInterestRate;  // in percentage (e.g., 4.0 = 4%)

    private static final double DEFAULT_INTEREST_RATE = 4.0;    // 4% per annum
    private static final double MINIMUM_BALANCE = 1000.0;       // ₹1,000

    // ──────────────────────────────────────────────
    //  Constructors
    // ──────────────────────────────────────────────
    /**
     * Creates a Savings Account with default interest rate.
     */
    public SavingsAccount(String accountNumber, String fullName, String phoneNumber,
                          String email, String address, double initialDeposit) {
        super(accountNumber, fullName, phoneNumber, email, address, initialDeposit);
        this.annualInterestRate = DEFAULT_INTEREST_RATE;
    }

    /**
     * Creates a Savings Account with a custom interest rate.
     */
    public SavingsAccount(String accountNumber, String fullName, String phoneNumber,
                          String email, String address, double initialDeposit,
                          double annualInterestRate) {
        super(accountNumber, fullName, phoneNumber, email, address, initialDeposit);
        this.annualInterestRate = annualInterestRate;
    }

    // ──────────────────────────────────────────────
    //  Overridden Abstract Methods (Polymorphism)
    // ──────────────────────────────────────────────
    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public double getMinimumBalance() {
        return MINIMUM_BALANCE;
    }

    @Override
    public String applyAccountRules() {
        return String.format("Interest Rate: %.1f%% | Min Bal: ₹%.0f",
                annualInterestRate, MINIMUM_BALANCE);
    }

    // ──────────────────────────────────────────────
    //  Interest Calculation (Bonus Feature)
    // ──────────────────────────────────────────────
    /**
     * Calculates and credits monthly interest to the account.
     * Formula: Monthly Interest = (Balance × Annual Rate) / (12 × 100)
     *
     * @return The interest amount credited
     */
    public double calculateAndCreditInterest() {
        double monthlyInterest = (getBalance() * annualInterestRate) / (12 * 100);

        if (monthlyInterest > 0) {
            setBalance(getBalance() + monthlyInterest);

            // Record interest credit as a transaction
            addTransaction(new Transaction(
                    Transaction.TransactionType.INTEREST,
                    monthlyInterest,
                    getBalance(),
                    "Monthly Interest Credit"
            ));

            System.out.printf("\n  💵 Interest Credited: ₹%.2f%n", monthlyInterest);
            System.out.printf("  📊 Interest Rate: %.1f%% per annum%n", annualInterestRate);
            System.out.printf("  💰 New Balance: ₹%.2f%n", getBalance());
        }

        return monthlyInterest;
    }

    /**
     * Returns the projected annual interest based on current balance.
     */
    public double getProjectedAnnualInterest() {
        return (getBalance() * annualInterestRate) / 100;
    }

    // ──────────────────────────────────────────────
    //  Getters and Setters
    // ──────────────────────────────────────────────
    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    public void setAnnualInterestRate(double annualInterestRate) {
        if (annualInterestRate >= 0 && annualInterestRate <= 15) {
            this.annualInterestRate = annualInterestRate;
        } else {
            System.out.println("  ❌ Invalid interest rate. Must be between 0% and 15%.");
        }
    }
}
