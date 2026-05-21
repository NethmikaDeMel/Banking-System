package lk.jiat.app.core.service;

import jakarta.ejb.Local;
import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.model.Account;
import lk.jiat.app.core.model.Transaction;
import lk.jiat.app.core.model.TransactionType;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Local
public interface TransactionService {

    Transaction recordTransaction(Account account, TransactionType type, BigDecimal amount, String description) throws BankingException;

    Transaction transferFunds(String sourceAccountNumber, String targetAccountNumber, BigDecimal amount, String description) throws BankingException;

    List<Transaction> getTransactionHistory(String accountNumber, Date startDate, Date endDate) throws BankingException;

//    void processScheduledTransferBMT(int transactionId) throws BankingException;

    Transaction scheduleTransfer(String sourceAccountNumber, String targetAccountNumber, BigDecimal amount, String description, Date scheduledDate) throws BankingException;

    void processScheduledTransfer(int transactionId) throws BankingException;

    List<Transaction> getPendingScheduledTransfers(Date upToDate);

    List<Transaction> getPendingScheduledTransfersForManualExecution(Date upToDate);

    void updateTransactionStatus(Transaction transaction);

}
