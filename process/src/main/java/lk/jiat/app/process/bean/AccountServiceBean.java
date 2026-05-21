package lk.jiat.app.process.bean;

import lk.jiat.app.core.model.*;
import lk.jiat.app.core.exception.BankingException;
import lk.jiat.app.core.service.AccountService;
import lk.jiat.app.core.service.TransactionService;
import jakarta.ejb.Stateless;
import jakarta.ejb.EJB;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.NoResultException;
import jakarta.annotation.security.RolesAllowed;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class AccountServiceBean implements AccountService {

    @PersistenceContext(unitName = "BankPU")
    private EntityManager em;

    @EJB
    private TransactionService transactionService;

    private String generateAccountNumber() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    @RolesAllowed({"ADMIN", "TELLER"})
    @Override
    public Account createAccount(User user, String accountNumber, BigDecimal initialBalance, AccountType accountType) throws BankingException {
        if (user == null) {
            throw new BankingException("Enter a user to create account.");
        }
        if (initialBalance == null || initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new BankingException("Invalid initial balance");
        }
        if (accountType == null) {
            throw new BankingException("Select an account type");
        }

        User managedUser = em.find(User.class, user.getId());
        if (managedUser == null) {
            throw new BankingException("User not found.");
        }
        if (managedUser.getStatus() != Status.ACTIVE) {
            throw new BankingException("inactive user");
        }

        String finalAccountNumber = accountNumber;
        if (finalAccountNumber == null) {
            finalAccountNumber = generateAccountNumber();

            if (getAccountByNumber(finalAccountNumber) != null) {
                throw new BankingException("Failed to generate a unique account number");
            }
        } else {

            if (getAccountByNumber(finalAccountNumber) != null) {
                throw new BankingException("Account number already exists.");
            }
        }

        Account account = new Account();
        account.setUser(managedUser);
        account.setAccountNumber(finalAccountNumber);
        account.setBalance(initialBalance);
        account.setAccountType(accountType);
        account.setCreationDate(new Date());
        account.setLastUpdateDate(new Date());
        account.setActive(true);

        try {
            em.persist(account);
            em.flush();

            if (initialBalance.compareTo(BigDecimal.ZERO) > 0) {

                transactionService.recordTransaction(account, TransactionType.DEPOSIT, initialBalance, "Initial deposit");
            }

            System.out.println("Account created successfully: " + account.getAccountNumber() + " for user " + user.getEmail());
            return account;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BankingException("Failed to create account: " + e.getMessage(), e);
        }
    }

    @RolesAllowed({"ADMIN", "TELLER", "USER"})
    @Override
    public Account getAccountByNumber(String accountNumber) {
        try {
            return em.createNamedQuery("Account.findByAccountNumber", Account.class)
                    .setParameter("accountNumber", accountNumber)
                    .getSingleResult();
        } catch (NoResultException e) {
            System.out.println("account search");
            System.out.println("Account not found.");
            return null;
        }
    }

    @RolesAllowed({"ADMIN", "TELLER", "USER"})
    @Override
    public Account getAccountById(int accountId) {
        return em.find(Account.class, accountId);
    }

    @RolesAllowed({"ADMIN", "TELLER", "USER"})
    @Override
    public List<Account> getAccountsByUser(User user) {
        if (user == null ) {
            return List.of();
        }
        User managedUser = em.find(User.class, user.getId());
        if (managedUser == null) {
            return List.of();
        }
        return em.createNamedQuery("Account.findByUser", Account.class)
                .setParameter("user", managedUser)
                .getResultList();
    }

    @RolesAllowed({"ADMIN", "TELLER"})
    @Override
    public List<Account> getAllAccounts() {
        return em.createNamedQuery("Account.findAll", Account.class)
                .getResultList();
    }


    @RolesAllowed({"ADMIN", "TELLER", "USER"})
    @Override
    public void deposit(String accountNumber, BigDecimal amount) throws BankingException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("Invalid deposit amount");
        }

        Account account = getAccountByNumber(accountNumber);
        if (account == null) {
            System.out.println("deposit account not found.");
            throw new BankingException("Account not found.");
        }
        if (!account.isActive()) {
            throw new BankingException("Account is inactive");
        }

        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        account.setLastUpdateDate(new Date());
        em.merge(account);

        System.out.println("Account updated successfully: " + account.getAccountNumber());
        transactionService.recordTransaction(account, TransactionType.DEPOSIT, amount, "Cash Deposit");

        System.out.println("Deposited " + amount + " into account " + accountNumber + ". New balance: " + newBalance);
    }

    @RolesAllowed({"ADMIN", "TELLER", "USER"})
    @Override
    public void withdraw(String accountNumber, BigDecimal amount) throws BankingException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankingException("Invalid withdrawal amount");
        }

        Account account = getAccountByNumber(accountNumber);
        if (account == null) {
            throw new BankingException("Account  not found.");
        }
        if (!account.isActive()) {
            throw new BankingException("Account is inactive");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new BankingException("Insufficient funds in account " + accountNumber + ". Current balance: " + account.getBalance());
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        account.setLastUpdateDate(new Date());
        em.merge(account);

        transactionService.recordTransaction(account, TransactionType.WITHDRAWAL, amount, "Cash Withdrawal");

        System.out.println("Withdrew " + amount + " from account " + accountNumber + ". New balance: " + newBalance);
    }

    @RolesAllowed("ADMIN")
    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void applyInterest(String accountNumber) throws BankingException {
        Account account = getAccountByNumber(accountNumber);
        if (account == null) {
            throw new BankingException("Account " + accountNumber + " not found for interest calculation.");
        }
        if (!account.isActive()) {
            System.out.println("inactive account - no interest: " + accountNumber);
            return;
        }
        if (account.getAccountType() != AccountType.SAVINGS) {
            System.out.println("non-SAVINGS account - no interest: " + accountNumber);
            return;
        }

        //0.5% monthly interest
        BigDecimal interestRate = new BigDecimal("0.005"); // 0.5%
        BigDecimal interestAmount = account.getBalance().multiply(interestRate)
                .setScale(2, BigDecimal.ROUND_HALF_UP); // round to 2 decimal places

        if (interestAmount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal newBalance = account.getBalance().add(interestAmount);
            account.setBalance(newBalance);
            account.setLastUpdateDate(new Date());
            em.merge(account);

            transactionService.recordTransaction(account, TransactionType.INTEREST_EARNED, interestAmount, "Monthly Interest");

            System.out.println("Applied interest of " + interestAmount + " to account " + accountNumber + ". New balance: " + newBalance);
        } else {
            System.out.println("No interest applied for account " + accountNumber);
        }
    }

    @RolesAllowed("ADMIN")
    @Override
    public void applyMonthlyInterestToAllAccounts() throws BankingException {
        System.out.println("Starting monthly interest application to all active savings accounts...");

        List<Account> allSavingsAccounts = em.createQuery("SELECT a FROM Account a WHERE a.accountType = :type AND a.active = TRUE", Account.class)
                .setParameter("type", AccountType.SAVINGS)
                .getResultList();

        for (Account account : allSavingsAccounts) {
            try {
                applyInterest(account.getAccountNumber()); //method has TransactionType.REQUIRED_NEW
            } catch (BankingException e) {
                System.err.println("Failed to apply interest to account " + account.getAccountNumber() + ": " + e.getMessage());
            } catch (Exception e) {
                System.err.println("An unexpected error occurred applying interest to account " + account.getAccountNumber() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
        System.out.println("Completed monthly interest process");
    }


    @RolesAllowed("ADMIN")
    @Override
    public void deactivateAccount(int accountId) throws BankingException {
        Account account = getAccountById(accountId);
        if (account == null) {
            throw new BankingException("Account not found.");
        }
        if (!account.isActive()) {
            throw new BankingException("Account is already inactive.");
        }
        account.setActive(false);
        account.setLastUpdateDate(new Date());
        em.merge(account);
        System.out.println("Account deactivated: " + account.getAccountNumber());
    }

    @RolesAllowed("ADMIN")
    @Override
    public void activateAccount(int accountId) throws BankingException {
        Account account = getAccountById(accountId);
        if (account == null) {
            throw new BankingException("Account  not found.");
        }
        if (account.isActive()) {
            throw new BankingException("Account is already active.");
        }
        account.setActive(true);
        account.setLastUpdateDate(new Date());
        em.merge(account);
        System.out.println("Account activated: " + account.getAccountNumber());
    }

    @RolesAllowed({"ADMIN", "TELLER"})
    @Override
    public Account updateAccount(Account account) throws BankingException {
        if (account == null) {
            throw new BankingException("Account object required to update account.");
        }
        try {
            Account existingAccount = em.find(Account.class, account.getId());
            if (existingAccount == null) {
                throw new BankingException("Account with ID " + account.getId() + " not found for update.");
            }

            existingAccount.setAccountType(account.getAccountType());
            existingAccount.setActive(account.isActive());
            existingAccount.setLastUpdateDate(new Date());

            Account updatedAccount = em.merge(existingAccount);
            System.out.println("Account updated successfully: " + updatedAccount.getAccountNumber());
            return updatedAccount;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BankingException("Failed to update account: " + e.getMessage(), e);
        }
    }
}
