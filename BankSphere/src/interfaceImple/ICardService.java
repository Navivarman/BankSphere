package interfaceImple;

import entity.Card;
import exception.AccountNotFoundException;
import exception.CardExpiredException;
import exception.DatabaseConnectionException;
import java.math.BigDecimal;
import java.util.List;

public interface ICardService {
    List<Card> getCardsByAccountId(int accountId) throws DatabaseConnectionException;
    Card issueCard(int accountId) throws AccountNotFoundException, DatabaseConnectionException;
    boolean blockCard(int cardId) throws DatabaseConnectionException;
    boolean authorize(int cardId, BigDecimal amount) throws CardExpiredException, DatabaseConnectionException;
}