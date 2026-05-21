package lk.jiat.app.core.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "transactions")
@NamedQueries({
        @NamedQuery(name = "Transaction.findByAccountAndDateRange",
                query = "SELECT t FROM Transaction t WHERE t.account.accountNumber = :accountNumber AND t.transactionDate BETWEEN :startDate AND :endDate ORDER BY t.transactionDate DESC"),
        @NamedQuery(name = "Transaction.findPendingScheduledTransfers",
                query = "SELECT t FROM Transaction t WHERE t.isScheduled = TRUE AND t.status = 'PENDING' AND t.scheduledDate <= :upToDate"),
        @NamedQuery(name = "Transaction.findPendingScheduledTransfersManualExecution",
                query = "SELECT t FROM Transaction t WHERE t.isScheduled = TRUE AND t.status = 'PENDING' AND t.scheduledDate > :upToDate")
})
@Cacheable(false)
public class Transaction implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @ManyToOne
    private Account targetAccount;

    @Enumerated(EnumType.STRING)
    @Column
    private TransactionType type;

    @Column(precision = 19, scale = 4)
    private BigDecimal amount;

    @Temporal(TemporalType.TIMESTAMP)
    @Column
    private Date transactionDate;

    @Column(length = 255)
    private String description;

    @Column(length = 50)
    private String referenceNumber;

    @Column(length = 20)
    private String status;

    @Column
    private boolean isScheduled = false;

    @Temporal(TemporalType.TIMESTAMP)
    private Date scheduledDate;

    // For transfers, to link debit and credit entries
    @Column(length = 50)
    private String transactionGroupIdentifier;


    public Transaction() {
    }

    public Transaction(Account account, TransactionType type, BigDecimal amount, Date transactionDate, String description) {
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.description = description;
        this.status = "SUCCESS";
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public Account getTargetAccount() {
        return targetAccount;
    }

    public void setTargetAccount(Account targetAccount) {
        this.targetAccount = targetAccount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(Date transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(Date scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public boolean isScheduled() {
        return isScheduled;
    }

    public void setScheduled(boolean scheduled) {
        isScheduled = scheduled;
    }

    public String getTransactionGroupIdentifier() {
        return transactionGroupIdentifier;
    }

    public void setTransactionGroupIdentifier(String transactionGroupIdentifier) {
        this.transactionGroupIdentifier = transactionGroupIdentifier;
    }
}
