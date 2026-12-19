package ru.learning.bank.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = new BigDecimal("0.00");

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AccountStatus status = AccountStatus.OPEN;

    protected Account() {}

    Account(Client client, String name) {
        this.client = Objects.requireNonNull(client, "Клиент обязателен");
        rename(name);
    }

    public Long getId() { return id; }
    public Client getClient() { return client; }
    public String getName() { return name; }
    public BigDecimal getBalance() { return balance; }
    public AccountStatus getStatus() { return status; }

    public void rename(String name) {
        requireOpen();
        if (name == null || name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException("Некорректное название счёта");
        }
        this.name = name.strip();
    }

    public void deposit(BigDecimal amount) {
        requireOpen();
        BigDecimal updated = balance.add(normalizeAmount(amount));
        if (updated.precision() > 19) {
            throw new IllegalArgumentException("Превышен допустимый баланс");
        }
        balance = updated;
    }

    public void withdraw(BigDecimal amount) {
        requireOpen();
        BigDecimal normalized = normalizeAmount(amount);
        if (balance.compareTo(normalized) < 0) {
            throw new IllegalArgumentException("Недостаточно средств");
        }
        balance = balance.subtract(normalized);
    }

    public void close() {
        if (balance.signum() != 0) {
            throw new IllegalStateException("Нельзя закрыть счёт с ненулевым балансом");
        }
        status = AccountStatus.CLOSED;
    }

    private void requireOpen() {
        if (status != AccountStatus.OPEN) {
            throw new IllegalStateException("Счёт закрыт");
        }
    }

    static BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        final BigDecimal normalized;
        try {
            normalized = amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Сумма: максимум два знака после запятой");
        }
        if (normalized.precision() > 19) {
            throw new IllegalArgumentException("Сумма слишком велика");
        }
        return normalized;
    }
}
