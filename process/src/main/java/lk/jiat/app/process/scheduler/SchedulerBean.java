package lk.jiat.app.process.scheduler;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.ejb.EJB;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;

import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.model.Account;
import lk.jiat.app.core.model.Transaction;
import lk.jiat.app.core.model.TransactionType;
import lk.jiat.app.core.service.AccountService;
import lk.jiat.app.core.service.TransactionService;
import lk.jiat.app.core.util.FileLogger;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Singleton
@Startup
public class SchedulerBean {

    @EJB
    private AccountService accountService;

    @EJB
    private TransactionService transactionService;

    @PostConstruct
    public void initialize() {
        FileLogger.log("SchedulerBean initialized. Automated tasks are ready.");
    }

    @Schedule(dayOfMonth = "1", hour = "0", minute = "0", second = "0", persistent = false, info = "MonthlyInterestCalc")
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void runMonthlyInterestCalculation() {
        FileLogger.log("Starting monthly interest calculation at " + new Date());
        try {
            List<Account> allAccounts = accountService.getAllAccounts();
            BigDecimal interestRate = new BigDecimal("0.005");

            for (Account account : allAccounts) {
                if (account.getAccountType() == lk.jiat.app.core.model.AccountType.SAVINGS) {
                    BigDecimal currentBalance = account.getBalance();
                    BigDecimal interestAmount = currentBalance.multiply(interestRate);

                    if (interestAmount.compareTo(BigDecimal.ZERO) > 0) {
                        try {
                            accountService.deposit(account.getAccountNumber(), interestAmount);

                            transactionService.recordTransaction(
                                    account,
                                    TransactionType.INTEREST_EARNED,
                                    interestAmount,
                                    "Monthly interest applied"
                            );
                            FileLogger.log("Applied interest of " + interestAmount + " to account " + account.getAccountNumber());
                        } catch (BankingException e) {
                            FileLogger.logError("Failed to apply interest to account " + account.getAccountNumber() + ": " + e.getMessage());
                        }
                    }
                }
            }
            FileLogger.log("Monthly interest calculation completed.");
        } catch (Exception e) {
            FileLogger.logError("Error during monthly interest calculation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Schedule(hour = "*", minute = "0", persistent = false, info = "ProcessScheduledTransfers")
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void processPendingScheduledTransfers() {
        FileLogger.log("Starting processing of pending scheduled transfers at " + new Date());
        try {

            List<Transaction> pendingScheduledTransactions = transactionService.getPendingScheduledTransfers(new Date());
            System.out.println(pendingScheduledTransactions.size());

            if (pendingScheduledTransactions.isEmpty()) {
                FileLogger.log("No pending scheduled transfers found.");
                return;
            }

            for (Transaction scheduledTransaction : pendingScheduledTransactions) {
                try {

                    transactionService.processScheduledTransfer(scheduledTransaction.getId());
                    FileLogger.log("Successfully processed scheduled transfer with ID: " + scheduledTransaction.getId());
                } catch (BankingException e) {

                    FileLogger.logError("Failed to process scheduled transfer with ID " + scheduledTransaction.getId() + ": " + e.getMessage());
                }
            }
            FileLogger.log("Processing of pending scheduled transfers completed.");
        } catch (Exception e) {
            FileLogger.logError("Error during processing of pending scheduled transfers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void processPendingScheduledTransfersManualExecution() {
        FileLogger.log("Starting Manual processing of pending scheduled transfers at " + new Date());
        try {

            List<Transaction> pendingScheduledTransactions = transactionService.getPendingScheduledTransfersForManualExecution(new Date());
            System.out.println(pendingScheduledTransactions.size());

            if (pendingScheduledTransactions.isEmpty()) {
                FileLogger.log("No pending scheduled transfers found.");
                return;
            }

            for (Transaction scheduledTransaction : pendingScheduledTransactions) {
                try {

                    transactionService.processScheduledTransfer(scheduledTransaction.getId());
                    FileLogger.log("Successfully processed scheduled transfer with ID: " + scheduledTransaction.getId());
                } catch (BankingException e) {

                    FileLogger.logError("Failed to process scheduled transfer with ID " + scheduledTransaction.getId() + ": " + e.getMessage());
                }
            }
            FileLogger.log("Manual Processing of all pending scheduled transfers completed.");
        } catch (Exception e) {
            FileLogger.logError("Error during processing of pending scheduled transfers: " + e.getMessage());
            e.printStackTrace();
        }
    }


    //manual methods for testing
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
    public void runMonthlyInterestCalculationManual() {
        FileLogger.log("Manual trigger for Montly Interest Calculation");
        this.runMonthlyInterestCalculation();
    }

//    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
//    public void processPendingScheduledTransfersManual() {
//        FileLogger.log("Manual trigger for Scheduled Transfers Processing");
//        this.processPendingScheduledTransfers();
//    }
}
