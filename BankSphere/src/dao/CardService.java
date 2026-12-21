package dao;

import entity.Account;
import entity.Card;
import entity.CheckingAccount;
import exception.AccountNotFoundException;
import exception.CardExpiredException;
import exception.DatabaseConnectionException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import interfaceImple.IAccountService;
import interfaceImple.ICardService;
import util.DBConnection;

public class CardService implements ICardService {
    public static Connection connection;
    private final IAccountService accountService;

    public CardService() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
        this.accountService = new AccountService();
    }

    private Connection getActiveConnection() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
        return connection;
    }

    @Override
    public List<Card> getCardsByAccountId(int accountId) throws DatabaseConnectionException {
        List<Card> cards = new ArrayList<>();
        String sql = "SELECT CardID, AccountID, CardNumberMasked, ExpiryDate, Status FROM Card WHERE AccountID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cards.add(mapCard(rs));
                }
            }
            return cards;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to fetch cards for account ID: " + accountId, e);
        }
    }

    @Override
    public Card issueCard(int accountId) throws AccountNotFoundException, DatabaseConnectionException {
        Account account = accountService.getAccountById(accountId);
        if (!"Active".equalsIgnoreCase(account.getStatus())) {
            throw new IllegalStateException(
                    "Cannot issue card for non-active account " + accountId + " (status: " + account.getStatus() + ")");
        }
        String masked = "**** **** " + ThreadLocalRandom.current().nextInt(1000, 10000);
        LocalDate expiry = LocalDate.now().plusYears(3);

        String sql = "INSERT INTO Card (AccountID, CardNumberMasked, ExpiryDate, Status) VALUES (?, ?, ?, 'Active')";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, accountId);
            ps.setString(2, masked);
            ps.setDate(3, Date.valueOf(expiry));
            ps.executeUpdate();
            int cardId = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cardId = keys.getInt(1);
                }
            }
            return new Card(cardId, accountId, masked, expiry, "Active");
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to issue card", e);
        }
    }

    @Override
    public boolean blockCard(int cardId) throws DatabaseConnectionException {
        String sql = "UPDATE Card SET Status = 'Blocked' WHERE CardID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, cardId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to block card ID: " + cardId, e);
        }
    }

    @Override
    public boolean authorize(int cardId, BigDecimal amount) throws CardExpiredException, DatabaseConnectionException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Authorization amount must be greater than zero");
        }
        String sql = "SELECT CardID, AccountID, CardNumberMasked, ExpiryDate, Status FROM Card WHERE CardID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, cardId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                Card card = mapCard(rs);
                if (card.isExpired() || "Expired".equalsIgnoreCase(card.getStatus())) {
                    updateStatus(cardId, "Expired");
                    throw new CardExpiredException("Card " + cardId + " has expired");
                }
                if (!"Active".equalsIgnoreCase(card.getStatus())) {
                    return false;
                }
                Account account;
                try {
                    account = accountService.getAccountById(card.getAccountId());
                } catch (AccountNotFoundException e) {
                    return false;
                }
                if (!"Active".equalsIgnoreCase(account.getStatus())) {
                    return false;
                }
                BigDecimal availableFunds = account.getBalance();
                if (account instanceof CheckingAccount checking) {
                    availableFunds = availableFunds.add(checking.getOverdraftLimit().subtract(checking.getOverdraftUsed()));
                }
                return availableFunds.compareTo(amount) >= 0;
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to authorize card ID: " + cardId, e);
        }
    }

    private void updateStatus(int cardId, String status) throws SQLException, DatabaseConnectionException {
        try (PreparedStatement ps = getActiveConnection().prepareStatement("UPDATE Card SET Status = ? WHERE CardID = ?")) {
            ps.setString(1, status);
            ps.setInt(2, cardId);
            ps.executeUpdate();
        }
    }

    private Card mapCard(ResultSet rs) throws SQLException {
        return new Card(
                rs.getInt("CardID"),
                rs.getInt("AccountID"),
                rs.getString("CardNumberMasked"),
                rs.getDate("ExpiryDate").toLocalDate(),
                rs.getString("Status")
        );
    }
}