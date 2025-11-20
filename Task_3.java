import java.util.Scanner;
import java.util.InputMismatchException;

// Class to handle the core banking logic and balance storage
class BankAccount {
    private double balance;

    public BankAccount(double initialBalance) {
        this.balance = initialBalance;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        balance += amount;
    }

    /**
     * Attempts to withdraw an amount, checking for sufficient funds.
     * @return true if withdrawal is successful, false otherwise.
     */
    public boolean withdraw(double amount) {
        if (amount > balance) {
            return false; 
        }
        balance -= amount;
        return true; 
    }
}

// Class to handle user interaction and transaction flow
class ATM {
    private BankAccount account;
    private Scanner scanner;
    
    public ATM(BankAccount account, Scanner scanner) {
        this.account = account;
        this.scanner = scanner;
    }

    public void checkBalance() {
        System.out.printf("\nBalance Check: Current balance is $%.2f\n", account.getBalance());
    }

    public void deposit() {
        double amount = getValidTransactionAmount("deposit");
        if (amount > 0) {
            account.deposit(amount);
            System.out.printf("Transaction Successful: Deposited $%.2f.\n", amount);
            checkBalance();
        }
    }

    public void withdraw() {
        double amount = getValidTransactionAmount("withdraw");
        if (amount <= 0) {
            return;
        }
        
        if (account.withdraw(amount)) {
            System.out.printf("Transaction Successful: Withdrew $%.2f.\n", amount);
            checkBalance();
        } else {
            System.out.println("Transaction Failed: Insufficient funds in the account.");
            checkBalance();
        }
    }
    
    /**
     * Prompts for and validates a positive transaction amount.
     */
    private double getValidTransactionAmount(String type) {
        double amount = -1;
        while (amount <= 0) {
            System.out.printf("Enter amount to %s: $", type);
            try {
                if (scanner.hasNextDouble()) {
                    amount = scanner.nextDouble();
                    if (amount <= 0) {
                        System.out.println("Error: Amount must be a positive value.");
                    }
                } else {
                    System.out.println("Error: Invalid input. Please enter a numerical amount.");
                    scanner.next(); 
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Invalid input format.");
                scanner.next();
            }
        }
        return amount;
    }

    public void run() {
        int choice;
        
        System.out.println("--- Welcome to the ATM Service ---");
        
        do {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Funds");
            System.out.println("3. Withdraw Cash");
            System.out.println("4. Exit");
            System.out.print("Please enter your choice (1-4): ");
            
            try {
                if (scanner.hasNextInt()) {
                    choice = scanner.nextInt();
                    
                    switch (choice) {
                        case 1: checkBalance(); break;
                        case 2: deposit(); break;
                        case 3: withdraw(); break;
                        case 4: 
                            System.out.println("\nThank you for using the ATM. Session ended.");
                            break;
                        default:
                            System.out.println("Invalid choice. Please select 1, 2, 3, or 4.");
                    }
                } else {
                    System.out.println("Invalid input. Please enter a number.");
                    scanner.next(); 
                    choice = 0; // Keep loop running
                }
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
                choice = 0;
            }
            
        } while (choice != 4);
    }
}

public class Task_3 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Initialize account with a starting balance
        BankAccount userAccount = new BankAccount(500.00); 
        
        // Create the ATM instance
        ATM atmMachine = new ATM(userAccount, scanner);
        
        // Start the application loop
        atmMachine.run();
        scanner.close();
    }
}