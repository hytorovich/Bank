package ru.learning.bank.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

// Имя JPQL отличается от имени Java-класса: избегаем неоднозначности с TRANSACTION.
@Entity(name = "BankTransaction")
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private Account toAccount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private TransactionStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Transaction() {}

    public Transaction(Account fromAccount, Account toAccount, BigDecimal amount,
                       TransactionType type, Instant createdAt) {
        this.type = Objects.requireNonNull(type);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.amount = Account.normalizeAmount(amount);

        boolean valid = switch (type) {
            case DEPOSIT -> fromAccount == null && toAccount != null;
            case WITHDRAW -> fromAccount != null && toAccount == null;
            case TRANSFER -> fromAccount != null && toAccount != null
                    && fromAccount != toAccount
                    && (fromAccount.getId() == null || !fromAccount.getId().equals(toAccount.getId()));
        };

        // boolean valid;
        //
        // if (type == TransactionType.DEPOSIT) {
        //    valid = fromAccount == null && toAccount != null;
        //
        // } else if (type == TransactionType.WITHDRAW) {
        //    valid = fromAccount != null && toAccount == null;
        //
        // } else if (type == TransactionType.TRANSFER) {
        //    valid = fromAccount != null && toAccount != null
        //            && fromAccount != toAccount
        //            && (fromAccount.getId() == null
        //                || !fromAccount.getId().equals(toAccount.getId()));
        // } else {
        //    valid = false;
        // }

        if (!valid) {
            throw new IllegalArgumentException("Некорректные стороны операции");
        }

        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.status = TransactionStatus.SUCCESS;
    }

    public Long getId() { return id; }
    public Account getFromAccount() { return fromAccount; }
    public Account getToAccount() { return toAccount; }
    public BigDecimal getAmount() { return amount; }
    public TransactionType getType() { return type; }
    public TransactionStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
