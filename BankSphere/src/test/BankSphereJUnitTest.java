package test;

import dao.AccountService;
import dao.CardService;
import dao.CustomerService;
import dao.DatabaseContext;
import dao.FraudDetectionService;
import dao.ReportGenerator;
import dao.TransactionService;
import entity.Account;
import entity.Card;
import entity.CheckingAccount;
import entity.Customer;
import entity.FraudFlag;
import entity.SavingsAccount;
import entity.Transaction;
import entity.TransferTransaction;
import exception.AccountFrozenException;
import exception.CardExpiredException;
import exception.DatabaseConnectionException;
import exception.DuplicateCustomerException;
import exception.InvalidTransactionAmountException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import interfaceImple.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BankSphereJUnitTest {

    private static ICustomerService customerService;
    private static IAccountService accountService;
    private static ITransactionService transactionService;
    private static ICardService cardService;
    private static IFraudDetectionService fraudService;
    private static DatabaseContext dbContext;
    private static ReportGenerator reportGenerator;

    @BeforeAll
    static void initServices() throws DatabaseConnectionException {
        dbContext = new DatabaseContext();
        customerService = new CustomerService();
        accountService = new AccountService();
        transactionService = new TransactionService();
        cardService = new CardService();
        fraudService = new FraudDetectionService();
        reportGenerator = new ReportGenerator();
    }

    @Test
    @Order(1)
    void testDatabaseConnection() throws DatabaseConnectionException {
        assertTrue(dbContext.isConnected());
        assertNotNull(dbContext.getMetadataSummary());
    }

    @Test
    @Order(2)
    void testCustomerLookupAndDuplicateException() throws DatabaseConnectionException {
        Customer c1 = customerService.getCustomerById(1);
        assertNotNull(c1);
        assertEquals("NID101", c1.getNationalId());

        Customer duplicate = new Customer(0, "Test", "User", "dup@mail.com", "NID101");
        assertThrows(DuplicateCustomerException.class, () -> customerService.registerCustomer(duplicate));
    }

    @Test
    @Order(3)
    void testAccountLookupAndFrozenCloseException() throws Exception {
        Account activeSavings = accountService.getAccountById(1);
        assertNotNull(activeSavings);
        assertEquals("Active", activeSavings.getStatus());

        assertThrows(AccountFrozenException.class, () -> accountService.closeAccount(5));
    }

    @Test
    @Order(4)
    void testDomainInterestOverdraftAndTransfer() throws Exception {
        SavingsAccount savings = new SavingsAccount(
                10, 1, new BigDecimal("12000.00"), LocalDate.now(), "Active", new BigDecimal("0.06"));
        BigDecimal interest = savings.applyMonthlyInterest();
        assertEquals(0, interest.compareTo(new BigDecimal("60.00")));

        CheckingAccount checking = new CheckingAccount(
                11, 1, new BigDecimal("500.00"), LocalDate.now(), "Active", new BigDecimal("1000.00"));
        checking.withdraw(new BigDecimal("1200.00"));
        assertEquals(0, checking.getBalance().compareTo(new BigDecimal("-700.00")));

        TransferTransaction tx = new TransferTransaction(
                99, savings, checking, new BigDecimal("200.00"), LocalDateTime.now());
        tx.execute();
        assertEquals(0, checking.getBalance().compareTo(new BigDecimal("-500.00")));
    }

    @Test
    @Order(5)
    void testDepositAndInvalidAmountException() throws Exception {
        BigDecimal before = accountService.getAccountById(1).getBalance();
        Transaction deposited = transactionService.deposit(1, new BigDecimal("100.00"));
        BigDecimal after = accountService.getAccountById(1).getBalance();

        assertTrue(deposited.getTransactionId() > 0);
        assertEquals(0, after.subtract(before).compareTo(new BigDecimal("100.00")));

        assertThrows(InvalidTransactionAmountException.class,
                () -> transactionService.deposit(1, BigDecimal.ZERO));
    }

    @Test
    @Order(6)
    void testCardAuthorizationRules() throws Exception {
        List<Card> cards = cardService.getCardsByAccountId(1);
        assertFalse(cards.isEmpty());

        assertTrue(cardService.authorize(1, new BigDecimal("250.00")));
        assertFalse(cardService.authorize(4, new BigDecimal("250.00")));
        assertThrows(CardExpiredException.class,
                () -> cardService.authorize(3, new BigDecimal("250.00")));
    }

    @Test
    @Order(7)
    void testFraudFlagsAndReports() throws DatabaseConnectionException {
        List<FraudFlag> flags = fraudService.getUnreviewedFlags();
        assertNotNull(flags);

        Map<String, BigDecimal> monthly = reportGenerator.monthlyTransactionVolume();
        assertFalse(monthly.isEmpty());

        List<String> topSpenders = reportGenerator.topSpendingCustomers(3);
        assertFalse(topSpenders.isEmpty());
    }
}