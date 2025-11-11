import java.util.*;

public class Main {
    private static final Bank bank = new Bank();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            try {
                showMainMenu();
                int choice = Integer.parseInt(sc.nextLine().trim());
                switch (choice) {
                    case 1 -> createAccountFlow();
                    case 2 -> operationsFlow();
                    case 3 -> listAllAccounts();
                    case 4 -> {
                        System.out.println("Exiting. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        sc.close();
    }

    private static void showMainMenu() {
        System.out.println("\n=== Bank Simulator - Main Menu ===");
        System.out.println("1. Create an account");
        System.out.println("2. Perform operations on existing account");
        System.out.println("3. List all accounts");
        System.out.println("4. Exit");
        System.out.print("Enter choice: ");
    }

    private static void createAccountFlow() {
        try {
            System.out.print("Enter full name: ");
            String name = sc.nextLine();
            Account acc = bank.createAccount(name);
            System.out.println("Account created successfully! Account Number: " + acc.getAccountNumber());
        } catch (InvalidNameException e) {
            System.out.println("InvalidNameException: " + e.getMessage());
        }
    }

    private static void operationsFlow() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine().trim();
        try {
            bank.findAccount(accNo).orElseThrow(() -> new AccountNotFoundException("Account not found: " + accNo));
            boolean inOps = true;
            while (inOps) {
                showAccountMenu();
                try {
                    int ch = Integer.parseInt(sc.nextLine().trim());
                    switch (ch) {
                        case 1 -> depositFlow(accNo);
                        case 2 -> withdrawFlow(accNo);
                        case 3 -> transferFlow(accNo);
                        case 4 -> showBalanceFlow(accNo);
                        case 5 -> concurrentDemoFlow(accNo);
                        case 6 -> inOps = false;
                        default -> System.out.println("Invalid choice.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                }
            }
        } catch (AccountNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showAccountMenu() {
        System.out.println("\n--- Account Operations ---");
        System.out.println("1. Deposit");
        System.out.println("2. Withdraw");
        System.out.println("3. Transfer");
        System.out.println("4. Show balance");
        System.out.println("5. Demo concurrent ops (multithreading)");
        System.out.println("6. Return to main menu");
        System.out.print("Choose an option: ");
    }

    private static void depositFlow(String accNo) {
        try {
            System.out.print("Enter amount to deposit: ");
            double amt = Double.parseDouble(sc.nextLine().trim());
            bank.deposit(accNo, amt);
            System.out.println("Deposit successful. " + bank.showBalance(accNo));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void withdrawFlow(String accNo) {
        try {
            System.out.print("Enter amount to withdraw: ");
            double amt = Double.parseDouble(sc.nextLine().trim());
            bank.withdraw(accNo, amt);
            System.out.println("Withdrawal successful. " + bank.showBalance(accNo));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void transferFlow(String srcAcc) {
        try {
            System.out.print("Enter destination account number: ");
            String dst = sc.nextLine().trim();
            System.out.print("Enter amount to transfer: ");
            double amt = Double.parseDouble(sc.nextLine().trim());
            bank.transfer(srcAcc, dst, amt);
            System.out.println("Transfer successful.");
            System.out.println(bank.showBalance(srcAcc));
            System.out.println(bank.showBalance(dst));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void showBalanceFlow(String accNo) throws AccountNotFoundException {
        System.out.println(bank.showBalance(accNo));
    }

    private static void listAllAccounts() {
        List<String> list = bank.listAccounts();
        if (list.isEmpty()) System.out.println("No accounts yet.");
        else list.forEach(System.out::println);
    }

    private static void concurrentDemoFlow(String accNo) {
        try {
            System.out.println("Running concurrent demo (5 deposits of 100 and 5 withdrawals of 50) ...");
            bank.concurrentDemo(accNo);
            System.out.println("After demo: " + bank.showBalance(accNo));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
