package interfaceImple;

import entity.FraudFlag;
import exception.DatabaseConnectionException;
import exception.SuspiciousActivityException;
import java.util.List;

public interface IFraudDetectionService {
    FraudFlag evaluate(int transactionId) throws SuspiciousActivityException, DatabaseConnectionException;
    List<FraudFlag> getUnreviewedFlags() throws DatabaseConnectionException;
    boolean reviewFlag(int flagId) throws DatabaseConnectionException;
}