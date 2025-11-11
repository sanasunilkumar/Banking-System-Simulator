import java.util.concurrent.locks.ReentrantLock;

public class Account {
    private final String accountNumber;
    private final String holderName;
    private double balance;
    private final ReentrantLock lock = new ReentrantLock();

    public Account(String accountNumber, String holderName) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = 0.0;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    // thread-safe deposit
    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) throw new InvalidAmountException("Deposit amount must be positive.");
        lock.lock();
        try {
            balance += amount;
        } finally {
            lock.unlock();
        }
    }

    // thread-safe withdraw
    public void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0) throw new InvalidAmountException("Withdrawal amount must be positive.");
        lock.lock();
        try {
            if (amount > balance) throw new InsufficientBalanceException("Insufficient balance for withdrawal.");
            balance -= amount;
        } finally {
            lock.unlock();
        }
    }
}
