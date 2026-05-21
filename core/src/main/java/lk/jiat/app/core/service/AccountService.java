package lk.jiat.app.core.service;

import jakarta.ejb.Local;
import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.model.Account;
import lk.jiat.app.core.model.AccountType;
import lk.jiat.app.core.model.User;

import java.math.BigDecimal;
import java.util.List;

@Local
public interface AccountService {

    Account createAccount(User user, String accountNumber, BigDecimal initialBalance, AccountType accountType)  throws BankingException;

    Account getAccountByNumber(String accountNumber);

    Account getAccountById(int accountId);

    List<Account> getAccountsByUser(User user);

    List<Account> getAllAccounts();

    void deposit(String accountNumber, BigDecimal amount)  throws BankingException;

    void withdraw(String accountNumber, BigDecimal amount)  throws BankingException;

    void applyInterest(String accountNumber)  throws BankingException; // individul account interest

    void applyMonthlyInterestToAllAccounts()  throws BankingException; // for the timer services

    void deactivateAccount(int accountId)  throws BankingException;

    void activateAccount(int accountId)  throws BankingException;

    Account updateAccount(Account account)  throws BankingException;


}
