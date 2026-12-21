import dao.AccountService;
import dao.CardService;
import dao.CustomerService;
import dao.DatabaseContext;
import dao.FraudDetectionService;
import interfaceImple.IAccountService;
import interfaceImple.ICardService;
import interfaceImple.ICustomerService;
import interfaceImple.IFraudDetectionService;
import interfaceImple.ITransactionService;
import dao.ReportGenerator;
import dao.TransactionService;
import entity.CheckingAccount;
import entity.Customer;
import entity.FraudFlag;
import entity.SavingsAccount;
import entity.Transaction;
import entity.TransferTransaction;
import exception.AccountFrozenException;
import exception.AccountNotFoundException;
import exception.CardExpiredException;
import exception.DatabaseConnectionException;
import exception.DuplicateCustomerException;
import exception.InsufficientBalanceException;
import exception.InvalidTransactionAmountException;
import exception.SuspiciousActivityException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=============================================");
        System.out.println("      BANKSPHERE DIGITAL BANKING SYSTEM      ");
        System.out.println("=============================================");

        while (running) {
            printMainMenu();
            System.out.print("Enter your choice: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> handleCustomerOperations(scanner);
                    case "2" -> handleAccountOperations(scanner);
                    case "3" -> handleTransactionOperations(scanner);
                    case "4" -> handleCardOperations(scanner);
                    case "5" -> handleFraudDetectionOperations(scanner);
                    case "6" -> handleDatabaseContextOperations();
                    case "7" -> handleReportGeneratorOperations(scanner);
                    case "8" -> handleDomainOperationsDemo();
                    case "9" -> handleReportsMenu(scanner);
                    case "0" -> {
                        running = false;
                        System.out.println("Thank you for using BankSphere. Goodbye!");
                    }
                    default -> System.out.println("Invalid choice. Please enter a valid menu option.");
                }
            } catch (InsufficientBalanceException
                     | InvalidTransactionAmountException
                     | AccountFrozenException
                     | DuplicateCustomerException
                     | CardExpiredException
                     | AccountNotFoundException
                     | SuspiciousActivityException
                     | DatabaseConnectionException
                     | DateTimeParseException
                     | IllegalArgumentException
                     | IllegalStateException ex) {
                System.out.println("[Handled Error] " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("[Unexpected Error] " + ex.getMessage());
            }
        }

        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Customer operations");
        System.out.println("2. Account operations");
        System.out.println("3. Transaction operations");
        System.out.println("4. Card operations");
        System.out.println("5. Fraud Detection operations");
        System.out.println("6. Database Context operations");
        System.out.println("7. Report Generator operations");
        System.out.println("8. Domain operations demo");
        System.out.println("9. Reports");
        System.out.println("0. Exit");
    }

    // ==================== 1. CUSTOMER OPERATIONS ====================
    private static void handleCustomerOperations(Scanner scanner)
            throws DatabaseConnectionException, DuplicateCustomerException {
        ICustomerService customerService = new CustomerService();
        System.out.println("\n[Customer Operations]");
        System.out.println("a. Get Customer by ID");
        System.out.println("b. Get Customer by National ID");
        System.out.println("c. Register Customer");
        System.out.println("d. Update Customer");
        System.out.println("e. Delete Customer");
        System.out.println("f. List All Customers");
        System.out.print("Select sub-option: ");
        String op = scanner.nextLine().trim().toLowerCase();

        switch (op) {
            case "a" -> {
                System.out.print("Enter Customer ID: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                Customer c = customerService.getCustomerById(id);
                System.out.println(c != null ? c : "Customer not found.");
            }
            case "b" -> {
                System.out.print("Enter National ID: ");
                String nid = scanner.nextLine().trim();
                Customer c = customerService.getCustomerByNationalId(nid);
                System.out.println(c != null ? c : "Customer not found.");
            }
            case "c" -> {
                System.out.print("First Name: ");
                String fn = scanner.nextLine().trim();
                System.out.print("Last Name: ");
                String ln = scanner.nextLine().trim();
                System.out.print("Email: ");
                String email = scanner.nextLine().trim();
                System.out.print("National ID: ");
                String nid = scanner.nextLine().trim();
                Customer registered = customerService.registerCustomer(new Customer(0, fn, ln, email, nid));
                System.out.println("Registered: " + registered);
            }
            case "d" -> {
                System.out.print("Enter Customer ID to update: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                Customer existing = customerService.getCustomerById(id);
                if (existing == null) {
                    System.out.println("Customer not found.");
                    return;
                }
                System.out.print("New First Name [" + existing.getFirstName() + "]: ");
                String fn = scanner.nextLine().trim();
                System.out.print("New Last Name [" + existing.getLastName() + "]: ");
                String ln = scanner.nextLine().trim();
                System.out.print("New Email [" + existing.getEmail() + "]: ");
                String email = scanner.nextLine().trim();
                System.out.print("New National ID [" + existing.getNationalId() + "]: ");
                String nid = scanner.nextLine().trim();
                if (!fn.isEmpty()) existing.setFirstName(fn);
                if (!ln.isEmpty()) existing.setLastName(ln);
                if (!email.isEmpty()) existing.setEmail(email);
                if (!nid.isEmpty()) existing.setNationalId(nid);
                System.out.println("Updated: " + customerService.updateCustomer(existing));
            }
            case "e" -> {
                System.out.print("Enter Customer ID to delete: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.println("Deleted: " + customerService.deleteCustomer(id));
            }
            case "f" -> {
                List<Customer> list = customerService.getAllCustomers();
                if (list.isEmpty()) {
                    System.out.println("No customers found.");
                } else {
                    list.forEach(System.out::println);
                }
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    // ==================== 2. ACCOUNT OPERATIONS ====================
    private static void handleAccountOperations(Scanner scanner)
            throws AccountNotFoundException, AccountFrozenException, DatabaseConnectionException {
        IAccountService accountService = new AccountService();
        System.out.println("\n[Account Operations]");
        System.out.println("a. Get Account by ID");
        System.out.println("b. Get Accounts by Customer ID");
        System.out.println("c. Open Savings Account");
        System.out.println("d. Open Checking Account");
        System.out.println("e. Update Account Status / Balance");
        System.out.println("f. Close Account");
        System.out.print("Select sub-option: ");
        String op = scanner.nextLine().trim().toLowerCase();

        switch (op) {
            case "a" -> {
                System.out.print("Enter Account ID: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.println(accountService.getAccountById(id));
            }
            case "b" -> {
                System.out.print("Enter Customer ID: ");
                int custId = Integer.parseInt(scanner.nextLine().trim());
                var accounts = accountService.getAccountsByCustomerId(custId);
                if (accounts.isEmpty()) {
                    System.out.println("No accounts found for customer ID: " + custId);
                } else {
                    accounts.forEach(System.out::println);
                }
            }
            case "c" -> {
                System.out.print("Customer ID: ");
                int custId = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Initial Balance: ");
                BigDecimal bal = new BigDecimal(scanner.nextLine().trim());
                SavingsAccount sav = new SavingsAccount(0, custId, bal, LocalDate.now(), "Active", new BigDecimal("0.04"));
                System.out.println("Opened: " + accountService.openAccount(sav));
            }
            case "d" -> {
                System.out.print("Customer ID: ");
                int custId = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Initial Balance: ");
                BigDecimal bal = new BigDecimal(scanner.nextLine().trim());
                CheckingAccount chk = new CheckingAccount(0, custId, bal, LocalDate.now(), "Active", new BigDecimal("1000.00"));
                System.out.println("Opened: " + accountService.openAccount(chk));
            }
            case "e" -> {
                System.out.print("Account ID: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                var acc = accountService.getAccountById(id);
                System.out.print("New Status (Active/Frozen/Closed) [" + acc.getStatus() + "]: ");
                String status = scanner.nextLine().trim();
                if (!status.isEmpty()) acc.setStatus(status);
                System.out.print("New Balance [" + acc.getBalance() + "]: ");
                String balInput = scanner.nextLine().trim();
                if (!balInput.isEmpty()) acc.setBalance(new BigDecimal(balInput));
                System.out.println("Updated: " + accountService.updateAccount(acc));
            }
            case "f" -> {
                System.out.print("Account ID to close: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.println("Closed: " + accountService.closeAccount(id));
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    // ==================== 3. TRANSACTION OPERATIONS ====================
    private static void handleTransactionOperations(Scanner scanner)
            throws InvalidTransactionAmountException, AccountNotFoundException, AccountFrozenException,
            InsufficientBalanceException, SuspiciousActivityException, DatabaseConnectionException {
        ITransactionService txnService = new TransactionService();
        System.out.println("\n[Transaction Operations]");
        System.out.println("a. Deposit");
        System.out.println("b. Withdraw");
        System.out.println("c. Transfer");
        System.out.println("d. Account Statement");
        System.out.print("Select sub-option: ");
        String op = scanner.nextLine().trim().toLowerCase();

        switch (op) {
            case "a" -> {
                System.out.print("Account ID: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Amount: ");
                BigDecimal amt = new BigDecimal(scanner.nextLine().trim());
                Transaction txn = txnService.deposit(id, amt);
                System.out.println("Deposit recorded: " + txn);
            }
            case "b" -> {
                System.out.print("Account ID: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Amount: ");
                BigDecimal amt = new BigDecimal(scanner.nextLine().trim());
                Transaction txn = txnService.withdraw(id, amt);
                System.out.println("Withdrawal recorded: " + txn);
            }
            case "c" -> {
                System.out.print("From Account ID: ");
                int fromId = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("To Account ID: ");
                int toId = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Amount: ");
                BigDecimal amt = new BigDecimal(scanner.nextLine().trim());
                Transaction txn = txnService.transfer(fromId, toId, amt);
                System.out.println("Transfer recorded: " + txn);
            }
            case "d" -> {
                System.out.print("Account ID: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("From Date (YYYY-MM-DD): ");
                LocalDate from = LocalDate.parse(scanner.nextLine().trim());
                System.out.print("To Date (YYYY-MM-DD): ");
                LocalDate to = LocalDate.parse(scanner.nextLine().trim());
                List<Transaction> statement = txnService.getStatement(id, from, to);
                if (statement.isEmpty()) {
                    System.out.println("No transactions found for the specified range.");
                } else {
                    statement.forEach(System.out::println);
                }
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    // ==================== 4. CARD OPERATIONS ====================
    private static void handleCardOperations(Scanner scanner)
            throws AccountNotFoundException, CardExpiredException, DatabaseConnectionException {
        ICardService cardService = new CardService();
        System.out.println("\n[Card Operations]");
        System.out.println("a. Get Cards by Account ID");
        System.out.println("b. Issue Card");
        System.out.println("c. Block Card");
        System.out.println("d. Authorize Payment");
        System.out.print("Select sub-option: ");
        String op = scanner.nextLine().trim().toLowerCase();

        switch (op) {
            case "a" -> {
                System.out.print("Account ID: ");
                int acctId = Integer.parseInt(scanner.nextLine().trim());
                var cards = cardService.getCardsByAccountId(acctId);
                if (cards.isEmpty()) {
                    System.out.println("No cards found for account ID: " + acctId);
                } else {
                    cards.forEach(System.out::println);
                }
            }
            case "b" -> {
                System.out.print("Account ID: ");
                int acctId = Integer.parseInt(scanner.nextLine().trim());
                System.out.println("Issued: " + cardService.issueCard(acctId));
            }
            case "c" -> {
                System.out.print("Card ID to block: ");
                int cardId = Integer.parseInt(scanner.nextLine().trim());
                System.out.println("Blocked: " + cardService.blockCard(cardId));
            }
            case "d" -> {
                System.out.print("Card ID: ");
                int cardId = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Payment Amount: ");
                BigDecimal amt = new BigDecimal(scanner.nextLine().trim());
                System.out.println("Authorized: " + cardService.authorize(cardId, amt));
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    // ==================== 5. FRAUD DETECTION OPERATIONS ====================
    private static void handleFraudDetectionOperations(Scanner scanner)
            throws SuspiciousActivityException, DatabaseConnectionException {
        IFraudDetectionService fraudService = new FraudDetectionService();
        System.out.println("\n[Fraud Detection Operations]");
        System.out.println("a. Evaluate Transaction ID");
        System.out.println("b. List Unreviewed Fraud Flags");
        System.out.println("c. Review Fraud Flag");
        System.out.print("Select sub-option: ");
        String op = scanner.nextLine().trim().toLowerCase();

        switch (op) {
            case "a" -> {
                System.out.print("Transaction ID: ");
                int txnId = Integer.parseInt(scanner.nextLine().trim());
                FraudFlag flag = fraudService.evaluate(txnId);
                System.out.println(flag != null ? "Flagged: " + flag : "No suspicious pattern detected.");
            }
            case "b" -> {
                List<FraudFlag> unreviewed = fraudService.getUnreviewedFlags();
                if (unreviewed.isEmpty()) {
                    System.out.println("No unreviewed fraud flags.");
                } else {
                    unreviewed.forEach(System.out::println);
                }
            }
            case "c" -> {
                System.out.print("Flag ID to mark reviewed: ");
                int flagId = Integer.parseInt(scanner.nextLine().trim());
                System.out.println("Reviewed: " + fraudService.reviewFlag(flagId));
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    // ==================== 6. DATABASE CONTEXT OPERATIONS ====================
    private static void handleDatabaseContextOperations() throws DatabaseConnectionException {
        DatabaseContext dbContext = new DatabaseContext();
        System.out.println("\n[Database Context]");
        System.out.println("Connection Active: " + dbContext.isConnected());
        System.out.println("Metadata: " + dbContext.getMetadataSummary());
    }

    // ==================== 7 & 9. REPORT GENERATOR / REPORTS ====================
    private static void handleReportGeneratorOperations(Scanner scanner) throws DatabaseConnectionException {
        handleReportsMenu(scanner);
    }

    private static void handleReportsMenu(Scanner scanner) throws DatabaseConnectionException {
        ReportGenerator reportGenerator = new ReportGenerator();
        System.out.println("\n[Reports]");
        System.out.println("a. Account Statement (Date Range)");
        System.out.println("b. Monthly Transaction Volume");
        System.out.println("c. Top Spending Customers");
        System.out.println("d. Unreviewed Fraud Flags");
        System.out.print("Select report: ");
        String op = scanner.nextLine().trim().toLowerCase();

        switch (op) {
            case "a" -> {
                System.out.print("Account ID: ");
                int acctId = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("From Date (YYYY-MM-DD): ");
                LocalDate from = LocalDate.parse(scanner.nextLine().trim());
                System.out.print("To Date (YYYY-MM-DD): ");
                LocalDate to = LocalDate.parse(scanner.nextLine().trim());
                List<Transaction> rows = reportGenerator.statementReport(acctId, from, to);
                if (rows.isEmpty()) {
                    System.out.println("No transactions found for the specified range.");
                } else {
                    rows.forEach(System.out::println);
                }
            }
            case "b" -> {
                Map<String, BigDecimal> volume = reportGenerator.monthlyTransactionVolume();
                if (volume.isEmpty()) {
                    System.out.println("No transaction volume data found.");
                } else {
                    volume.forEach((month, total) -> System.out.println(month + " -> " + total));
                }
            }
            case "c" -> {
                System.out.print("How many top spenders to show? ");
                int limit = Integer.parseInt(scanner.nextLine().trim());
                List<String> spenders = reportGenerator.topSpendingCustomers(limit);
                if (spenders.isEmpty()) {
                    System.out.println("No spending records found.");
                } else {
                    spenders.forEach(System.out::println);
                }
            }
            case "d" -> {
                List<FraudFlag> flags = reportGenerator.unreviewedFraudFlagsReport();
                if (flags.isEmpty()) {
                    System.out.println("No unreviewed fraud flags.");
                } else {
                    flags.forEach(System.out::println);
                }
            }
            default -> System.out.println("Invalid report option.");
        }
    }

    // ==================== 8. DOMAIN CLASS OPERATIONS DEMO ====================
    private static void handleDomainOperationsDemo()
            throws InvalidTransactionAmountException, AccountFrozenException, InsufficientBalanceException, CardExpiredException {
        System.out.println("\n[Domain Class Operations Demo]");

        SavingsAccount savings = new SavingsAccount(
                201, 1, new BigDecimal("12000.00"), LocalDate.now(), "Active", new BigDecimal("0.06"));
        BigDecimal earnedInterest = savings.applyMonthlyInterest();
        System.out.println("Savings interest applied: " + earnedInterest + " | Balance: " + savings.getBalance());

        CheckingAccount checking = new CheckingAccount(
                202, 1, new BigDecimal("500.00"), LocalDate.now(), "Active", new BigDecimal("1000.00"));
        checking.withdraw(new BigDecimal("1200.00"));
        System.out.println("Checking after overdraft withdrawal (1200 on 500 bal + 1000 OD): Balance="
                + checking.getBalance() + ", OverdraftUsed=" + checking.getOverdraftUsed());

        TransferTransaction transferDemo = new TransferTransaction(
                301, savings, checking, new BigDecimal("400.00"), LocalDateTime.now());
        transferDemo.execute();
        System.out.println("After 400 transfer -> Savings: " + savings.getBalance()
                + ", Checking: Balance=" + checking.getBalance() + ", OverdraftUsed=" + checking.getOverdraftUsed());
    }
}