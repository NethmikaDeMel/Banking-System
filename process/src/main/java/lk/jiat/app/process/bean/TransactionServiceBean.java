package lk.jiat.app.process.bean;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.annotation.Resource;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;

import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.model.Account;
import lk.jiat.app.core.model.Transaction;
import lk.jiat.app.core.model.TransactionType;
import lk.jiat.app.core.service.AccountService;
import lk.jiat.app.core.service.TransactionService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;
//import jakarta.transaction.UserTransaction;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class TransactionServiceBean implements TransactionService {

    @PersistenceContext(unitName = "BankPU")
    private EntityManager em;

    @EJB
    private AccountService accountService;

//    @Resource
//    private UserTransaction userTransaction;

    @Override
    public Transaction recordTransaction(Account account, TransactionType type, BigDecimal amount, String description) throws BankingException {
        if (account == null || type == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("Invalid transaction details given for recording");
        }

        Account managedAccount = em.find(Account.class, account.getId());
        if (managedAccount == null) {
            throw new BankingException("Account not found for recording: " + account.getAccountNumber());
        }

        Transaction transaction = new Transaction();
        transaction.setAccount(managedAccount);
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setTransactionDate(new Date());
        transaction.setDescription(description);
        transaction.setStatus("SUCCESS");
        transaction.setScheduled(false); // Not a scheduled transaction
        transaction.setScheduledDate(null); // No scheduled date

        transaction.setReferenceNumber(UUID.randomUUID().toString().substring(0, 10));

        try {
            em.persist(transaction);
            System.out.println(transaction.toString());
            System.out.println("Transaction recorded: " + type + " " + amount + " for account " + managedAccount.getAccountNumber());
            return transaction;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BankingException("Failed to record transaction: " + e.getMessage(), e);
        }
    }

    @RolesAllowed({"ADMIN", "TELLER", "USER"})
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Transaction transferFunds(String sourceAccountNumber, String targetAccountNumber, BigDecimal amount, String description) throws BankingException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("invalid amount");
        }
        if (sourceAccountNumber == null || sourceAccountNumber.trim().isEmpty() ||
                targetAccountNumber == null || targetAccountNumber.trim().isEmpty()) {
            throw new BankingException("Source and target account numbers cannot be empty");
        }
        if (sourceAccountNumber.equals(targetAccountNumber)) {
            throw new BankingException("Cannot transfer funds to the same account");
        }

        Account sourceAccount = accountService.getAccountByNumber(sourceAccountNumber);
        Account targetAccount = accountService.getAccountByNumber(targetAccountNumber);

        if (sourceAccount == null) {
            throw new BankingException("Source account " + sourceAccountNumber + " not found.");
        }
        if (targetAccount == null) {
            throw new BankingException("Target account " + targetAccountNumber + " not found.");
        }
        if (!sourceAccount.isActive()) {
            throw new BankingException("Source account " + sourceAccountNumber + " is inactive.");
        }
        if (!targetAccount.isActive()) {
            throw new BankingException("Target account " + targetAccountNumber + " is inactive.");
        }

        // withdrawal
        accountService.withdraw(sourceAccountNumber, amount);
        System.out.println("Funds withdrawn from source account: " + sourceAccountNumber);

        // deposit
        accountService.deposit(targetAccountNumber, amount);
        System.out.println("Funds deposited to target account: " + targetAccountNumber);

        // Record transaction
        Transaction transferOutRecord = new Transaction();
        transferOutRecord.setAccount(sourceAccount);
        transferOutRecord.setTargetAccount(targetAccount);
        transferOutRecord.setType(TransactionType.TRANSFER_DEBIT);
        transferOutRecord.setAmount(amount);
        transferOutRecord.setTransactionDate(new Date());
        transferOutRecord.setDescription(description + " (Transfer to " + targetAccountNumber + ")");
        transferOutRecord.setStatus("SUCCESS");
        transferOutRecord.setScheduled(false);
        transferOutRecord.setScheduledDate(null);
        transferOutRecord.setReferenceNumber(UUID.randomUUID().toString().substring(0, 10));
        em.persist(transferOutRecord);

        Transaction transferInRecord = new Transaction();
        transferInRecord.setAccount(targetAccount);
        transferInRecord.setTargetAccount(sourceAccount);
        transferInRecord.setType(TransactionType.TRANSFER_CREDIT);
        transferInRecord.setAmount(amount);
        transferInRecord.setTransactionDate(new Date());
        transferInRecord.setDescription(description + " (Transfer from " + sourceAccountNumber + ")");
        transferInRecord.setStatus("SUCCESS");
        transferInRecord.setScheduled(false);
        transferInRecord.setScheduledDate(null);
        transferInRecord.setReferenceNumber(transferOutRecord.getReferenceNumber());
        em.persist(transferInRecord);


        System.out.println("Funds transferred successfully from " + sourceAccountNumber + " to " + targetAccountNumber + " amount " + amount);
        return transferOutRecord;
    }


    @RolesAllowed({"ADMIN", "TELLER", "USER"})
    @Override
    public List<Transaction> getTransactionHistory(String accountNumber, Date startDate, Date endDate) throws BankingException {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new BankingException("Account number cannot be empty");
        }
        if (startDate == null || endDate == null) {
            throw new BankingException("Start and end dates must be provided for transaction history.");
        }
        if (startDate.after(endDate)) {
            throw new BankingException("Start date cannot be after end date");
        }

        try {

            return em.createNamedQuery("Transaction.findByAccountAndDateRange", Transaction.class)
                    .setParameter("accountNumber", accountNumber) // Ensure this named query works by account number or account object
                    .setParameter("startDate", startDate)
                    .setParameter("endDate", endDate)
                    .getResultList();
        } catch (NoResultException e) {
            return List.of();
        } catch (Exception e) {
            e.printStackTrace();
            throw new BankingException("Failed to retrieve transaction history: " + e.getMessage(), e);
        }
    }


//    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
//    public void processScheduledTransferBMT(int transactionId) throws BankingException {
//        try {
//            userTransaction.begin();
//
//            System.out.println("BMT - Processing scheduled transfer for ID: " + transactionId);
//
//            Transaction scheduledTx = em.find(Transaction.class, transactionId);
//
//            if (scheduledTx == null || !scheduledTx.isScheduled() || !"PENDING".equals(scheduledTx.getStatus())) {
//                throw new BankingException("Scheduled transaction not found or not in PENDING status.");
//            }
//
//            // transfer
//            transferFunds(scheduledTx.getAccount().getAccountNumber(),
//                    scheduledTx.getTargetAccount().getAccountNumber(),
//                    scheduledTx.getAmount(),
//                    scheduledTx.getDescription() + " (Auto-processed BMT)");
//
//
//            scheduledTx.setStatus("SUCCESS");
//            scheduledTx.setTransactionDate(new Date());
//            em.merge(scheduledTx);
//            em.flush();
//
//            userTransaction.commit();
//            System.out.println("Scheduled transfer (BMT) processed successfully for ID: " + transactionId);
//
//        } catch (Exception e) {
//            try {
//                if (userTransaction != null) {
//                    userTransaction.rollback();
//                }
//            } catch (Exception rbEx) {
//                System.err.println("Rollback failed: " + rbEx.getMessage());
//            }
//            e.printStackTrace();
//            throw new BankingException("Failed to process scheduled transfer (BMT): " + e.getMessage(), e);
//        }
//    }


    @RolesAllowed("ADMIN")
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void processScheduledTransfer(int transactionId) throws BankingException {
        System.out.println("Processing scheduled transfer with CMT for ID: " + transactionId);
        try {
            Transaction scheduledTx = em.find(Transaction.class, transactionId);

            if (scheduledTx == null || !scheduledTx.isScheduled() || !"PENDING".equals(scheduledTx.getStatus())) {
                System.out.println("Scheduled transaction with ID " + transactionId + " not found or not in PENDING status.");
                return;
            }


            transferFunds(
                    scheduledTx.getAccount().getAccountNumber(),
                    scheduledTx.getTargetAccount().getAccountNumber(),
                    scheduledTx.getAmount(),
                    scheduledTx.getDescription() + " (Auto-processed CMT)"
            );


            scheduledTx.setStatus("SUCCESS");
            scheduledTx.setTransactionDate(new Date());
            em.merge(scheduledTx);

            System.out.println("Scheduled transfer (CMT) processed successfully for ID: " + transactionId);

        } catch (BankingException e) {
            Transaction failedTx = em.find(Transaction.class, transactionId);
            if (failedTx != null) {
                failedTx.setStatus("FAILED");
                failedTx.setDescription(failedTx.getDescription() + " (Error: " + e.getMessage() + ")");
                em.merge(failedTx);
            }
            System.err.println("Failed to process scheduled transfer for ID " + transactionId + ": " + e.getMessage());
            throw e;
        } catch (Exception e) {
            Transaction failedTx = em.find(Transaction.class, transactionId);
            if (failedTx != null) {
                failedTx.setStatus("FAILED");
                failedTx.setDescription(failedTx.getDescription() + " (System Error: " + e.getMessage() + ")");
                em.merge(failedTx);
            }
            e.printStackTrace();
            System.err.println("Unexpected error processing scheduled transfer for ID " + transactionId + ": " + e.getMessage());
            throw new BankingException("System error during scheduled transfer: " + e.getMessage(), e);
        }
    }


    @Override
    public List<Transaction> getPendingScheduledTransfers(Date upToDate) {
        return em.createNamedQuery("Transaction.findPendingScheduledTransfers", Transaction.class)
                .setParameter("upToDate", upToDate)
                .getResultList();
    }

    @Override
    public List<Transaction> getPendingScheduledTransfersForManualExecution(Date upToDate) {
        return em.createNamedQuery("Transaction.findPendingScheduledTransfersManualExecution", Transaction.class)
                .setParameter("upToDate", upToDate)
                .getResultList();
    }


    @Override
    public void updateTransactionStatus(Transaction transaction) {
        if (transaction != null && transaction.getId() > 0) {
            em.merge(transaction);
        }
    }

    @Override
    public Transaction scheduleTransfer(String sourceAccountNumber, String targetAccountNumber, BigDecimal amount, String description, Date scheduledDate) throws BankingException {
        if (scheduledDate == null || scheduledDate.before(new Date())) {
            throw new BankingException("Scheduled date must be in the future.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("Invalid amount for scheduled transfer.");
        }

        Account sourceAccount = accountService.getAccountByNumber(sourceAccountNumber);
        Account targetAccount = accountService.getAccountByNumber(targetAccountNumber);

        if (sourceAccount == null) {
            throw new BankingException("Source account " + sourceAccountNumber + " not found.");
        }
        if (targetAccount == null) {
            throw new BankingException("Target account " + targetAccountNumber + " not found.");
        }

        Transaction scheduledTransaction = new Transaction();
        scheduledTransaction.setAccount(sourceAccount);
        scheduledTransaction.setTargetAccount(targetAccount);
        scheduledTransaction.setType(TransactionType.TRANSFER_DEBIT);
        scheduledTransaction.setAmount(amount);
        scheduledTransaction.setDescription(description);
        scheduledTransaction.setScheduled(true);
        scheduledTransaction.setScheduledDate(scheduledDate);
        scheduledTransaction.setStatus("PENDING");
        scheduledTransaction.setTransactionDate(null);
        scheduledTransaction.setReferenceNumber(UUID.randomUUID().toString().substring(0, 10));

        try {
            em.persist(scheduledTransaction);
            System.out.println("Scheduled transfer created for " + sourceAccountNumber + " to " + targetAccountNumber + " on " + scheduledDate);
            return scheduledTransaction;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BankingException("Failed to schedule transfer: " + e.getMessage(), e);
        }
    }
}