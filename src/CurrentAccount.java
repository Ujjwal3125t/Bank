/**
 * CurrentAccount.java (Derived Class)
 * Extends BankAccount with overdraft facility and higher minimum balance.
 * 
 * OOP: Inheritance, Polymorphism, Encapsulation
 */
public class CurrentAccount extends BankAccount {

    private double overdraftLimit;
    private static final double DEFAULT_OVERDRAFT_LIMIT = 10000.0;
    private static final double MINIMUM_BALANCE = 5000.0;

    public CurrentAccount(String accountNumber, String fullName, String phoneNumber,
                          String email, String address, double initialDeposit) {
        super(accountNumber, fullName, phoneNumber, email, address, initialDeposit);
        this.overdraftLimit = DEFAULT_OVERDRAFT_LIMIT;
    }

    @Override
    public String getAccountType() {
        return "Current";
    }

    @Override
    public double getMinimumBalance() {
        return MINIMUM_BALANCE;
    }

    @Override
    public String applyAccountRules() {
        return String.format("Overdraft: Rs%.0f | Min Bal: Rs%.0f", overdraftLimit, MINIMUM_BALANCE);
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("\n  Error: Withdrawal amount must be greater than zero.");
            return false;
        }
        double maxWithdrawable = getBalance() + overdraftLimit - MINIMUM_BALANCE;
        if (amount > maxWithdrawable) {
            System.out.println("\n  Error: Amount exceeds withdrawal limit (including overdraft)!");
            System.out.printf("  Current Balance: Rs%.2f%n", getBalance());
            System.out.printf("  Overdraft Limit: Rs%.2f%n", overdraftLimit);
            System.out.printf("  Minimum Balance: Rs%.2f%n", MINIMUM_BALANCE);
            System.out.printf("  Max Withdrawable: Rs%.2f%n", maxWithdrawable);
            return false;
        }
        setBalance(getBalance() - amount);
        String desc = getBalance() < 0 ? "Withdrawal (Overdraft)" : "Cash Withdrawal";
        addTransaction(new Transaction(Transaction.TransactionType.WITHDRAWAL, amount, getBalance(), desc));
        System.out.printf("\n  Successfully withdrew Rs%.2f%n", amount);
        System.out.printf("  Remaining Balance: Rs%.2f%n", getBalance());
        if (getBalance() < MINIMUM_BALANCE) {
            System.out.printf("  Warning: Balance is below minimum (Rs%.0f)!%n", MINIMUM_BALANCE);
        }
        if (getBalance() < 0) {
            System.out.printf("  Warning: Using overdraft! Overdraft used: Rs%.2f%n", Math.abs(getBalance()));
        }
        return true;
    }

    public double getOverdraftLimit() { return overdraftLimit; }

    public void setOverdraftLimit(double overdraftLimit) {
        if (overdraftLimit >= 0) this.overdraftLimit = overdraftLimit;
        else System.out.println("  Overdraft limit cannot be negative.");
    }
}
