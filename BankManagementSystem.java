import java.io.*;
import java.util.*;

// Interface for Bank Operations
interface BankOperations {
    void deposit(double amount);
    void withdraw(double amount) throws Exception;
}

// Abstract Account class
abstract class Account implements BankOperations, Serializable {
    private int accountNumber;
    private String accountHolderName;
    protected double balance;

    public Account(int accountNumber, String name, double balance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = name;
        this.balance = balance;
    }

    public int getAccountNumber() { return accountNumber; }
    public String getAccountHolderName() { return accountHolderName; }
    public double getBalance() { return balance; }

    public void deposit(double amount) {
        balance += amount;
        System.out.println("Deposited: " + amount);
    }

    public abstract void withdraw(double amount) throws Exception;
    public abstract void displayDetails();
}

// Savings Account
class SavingsAccount extends Account {
    private double interestRate = 0.05;

    public SavingsAccount(int accNo, String name, double balance) {
        super(accNo, name, balance);
    }

    public void withdraw(double amount) throws Exception {
        if (amount > balance)
            throw new Exception("Insufficient balance!");
        balance -= amount;
        System.out.println("Withdrawn: " + amount);
    }

    public void calculateInterest() {
        System.out.println("Interest: " + (balance * interestRate));
    }

    public void displayDetails() {
        System.out.println("Savings Account - Account No: " + getAccountNumber()
                + ", Holder: " + getAccountHolderName()
                + ", Balance: " + balance);
    }
}

// Current Account
class CurrentAccount extends Account {
    private double overdraftLimit = 1000;

    public CurrentAccount(int accNo, String name, double balance) {
        super(accNo, name, balance);
    }

    public void withdraw(double amount) throws Exception {
        if (amount > balance + overdraftLimit)
            throw new Exception("Exceeds overdraft limit!");
        balance -= amount;
        System.out.println("Withdrawn: " + amount);
    }

    public void displayDetails() {
        System.out.println("Current Account - Account No: " + getAccountNumber()
                + ", Holder: " + getAccountHolderName()
                + ", Balance: " + balance);
    }
}

// Bank Class
class Bank {
    private ArrayList<Account> accounts = new ArrayList<>();
    private final String FILE_NAME = "accounts.txt";

    public void createAccount(Account account) {
        accounts.add(account);
        System.out.println("Account Created Successfully!");
        saveData();
    }

    public Account findAccount(int accNo) {
        for (Account acc : accounts) {
            if (acc.getAccountNumber() == accNo)
                return acc;
        }
        return null;
    }

    public void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(accounts);
        } catch (Exception e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            accounts = (ArrayList<Account>) ois.readObject();
        } catch (Exception e) {
            System.out.println("No previous data found.");
        }
    }

    public void displayAllAccounts() {
        for (Account acc : accounts) {
            acc.displayDetails();
        }
    }
}

// Main Class
public class BankManagementSystem {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Bank bank = new Bank();
        bank.loadData();

        boolean running = true;

        while (running) {
            System.out.println("\n===== Bank Management System =====");
            System.out.println("1. Create Savings Account");
            System.out.println("2. Create Current Account");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. View Accounts");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    System.out.print("Enter Account Number: ");
                    int accNo1 = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Name: ");
                    String name1 = sc.nextLine();

                    System.out.print("Enter Initial Balance: ");
                    double balance1 = sc.nextDouble();

                    bank.createAccount(new SavingsAccount(accNo1, name1, balance1));
                    break;

                case 2:
                    System.out.print("Enter Account Number: ");
                    int accNo2 = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Name: ");
                    String name2 = sc.nextLine();

                    System.out.print("Enter Initial Balance: ");
                    double balance2 = sc.nextDouble();

                    bank.createAccount(new CurrentAccount(accNo2, name2, balance2));
                    break;

                case 3:
                    System.out.print("Enter Account Number: ");
                    int depNo = sc.nextInt();

                    Account depAcc = bank.findAccount(depNo);
                    if (depAcc != null) {
                        System.out.print("Enter Amount to Deposit: ");
                        double depAmount = sc.nextDouble();
                        depAcc.deposit(depAmount);
                    } else {
                        System.out.println("Account not found!");
                    }
                    break;

                case 4:
                    System.out.print("Enter Account Number: ");
                    int witNo = sc.nextInt();

                    Account witAcc = bank.findAccount(witNo);
                    if (witAcc != null) {
                        System.out.print("Enter Amount to Withdraw: ");
                        double witAmount = sc.nextDouble();
                        try {
                            witAcc.withdraw(witAmount);
                        } catch (Exception e) {
                            System.out.println(e.getMessage());
                        }
                    } else {
                        System.out.println("Account not found!");
                    }
                    break;

                case 5:
                    bank.displayAllAccounts();
                    break;

                case 6:
                    running = false;
                    bank.saveData();
                    System.out.println("Thank you for using Bank Management System.");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }
        }

        sc.close();
    }
}
