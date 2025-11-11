import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.stream.Collectors;

public class Bank {
    private final ConcurrentHashMap<String, Account> accounts = new ConcurrentHashMap<>();

    public Account createAccount(String fullName) throws InvalidNameException {
        if (fullName == null || fullName.trim().isEmpty()) throw new InvalidNameException("Name cannot be empty.");
        String initials = generateInitials(fullName);
        String accNum;
        do {
            int rnd = ThreadLocalRandom.current().nextInt(1000, 10000); // 4-digit
            accNum = initials + rnd;
        } while (accounts.containsKey(accNum));
        Account acc = new Account(accNum, fullName.trim());
        accounts.put(accNum, acc);
        return acc;
    }

    private String generateInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty()) sb.append(Character.toUpperCase(p.charAt(0)));
        }
        if (sb.length() == 0) sb.append("U"); // fallback
        return sb.toString();
    }

    public Optional<Account> findAccount(String accNo) {
        return Optional.ofNullable(accounts.get(accNo));
    }

    public void deposit(String accNo, double amount) throws AccountNotFoundException, InvalidAmountException {
        Account acc = accounts.get(accNo);
        if (acc == null) throw new AccountNotFoundException("Account not found: " + accNo);
        acc.deposit(amount);
    }

    public void withdraw(String accNo, double amount) throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        Account acc = accounts.get(accNo);
        if (acc == null) throw new AccountNotFoundException("Account not found: " + accNo);
        acc.withdraw(amount);
    }

    public void transfer(String srcAcc, String dstAcc, double amount) throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        Account source = accounts.get(srcAcc);
        Account dest = accounts.get(dstAcc);
        if (source == null) throw new AccountNotFoundException("Source account not found: " + srcAcc);
        if (dest == null) throw new AccountNotFoundException("Destination account not found: " + dstAcc);
        if (amount <= 0) throw new InvalidAmountException("Transfer amount must be positive.");

        // lock ordering to avoid deadlocks: lock on smaller account number first
        Account first = source.getAccountNumber().compareTo(dest.getAccountNumber()) < 0 ? source : dest;
        Account second = first == source ? dest : source;

        synchronized (first) {
            synchronized (second) {
                // perform transfer using Account's thread-safe methods
                source.withdraw(amount);
                dest.deposit(amount);
            }
        }
    }

    public String showBalance(String accNo) throws AccountNotFoundException {
        Account acc = accounts.get(accNo);
        if (acc == null) throw new AccountNotFoundException("Account not found: " + accNo);
        return String.format("Account: %s | Name: %s | Balance: %.2f", acc.getAccountNumber(), acc.getHolderName(), acc.getBalance());
    }

    // list accounts using streams (functional programming)
    public List<String> listAccounts() {
        return accounts.values().stream()
                .map(a -> String.format("%s - %s - %.2f", a.getAccountNumber(), a.getHolderName(), a.getBalance()))
                .collect(Collectors.toList());
    }

    // Demo of concurrent operations on same account
    public void concurrentDemo(String accNo) throws AccountNotFoundException {
        Account acc = accounts.get(accNo);
        if (acc == null) throw new AccountNotFoundException("Account not found: " + accNo);

        Thread t1 = new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) acc.deposit(100);
            } catch (InvalidAmountException e) {
                System.err.println("Thread1 error: " + e.getMessage());
            }
        }, "Depositor-1");

        Thread t2 = new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) acc.withdraw(50);
            } catch (Exception e) {
                System.err.println("Thread2 error: " + e.getMessage());
            }
        }, "Withdrawer-1");

        t1.start(); t2.start();
        try { t1.join(); t2.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
