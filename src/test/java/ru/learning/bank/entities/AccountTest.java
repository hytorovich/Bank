package ru.learning.bank.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    private Account account;

    @BeforeEach
    void setUp() {
        Client client = new Client("Иван", "ivan@example.test", 25, "test-hash");
        account = client.openAccount("Тестовый");
    }

    @Test
    void opensWithZeroBalance() {
        assertEquals(new BigDecimal("0.00"), account.getBalance());
        assertEquals(AccountStatus.OPEN, account.getStatus());
    }

    @Test
    void depositAndWithdrawChangeBalance() {
        account.deposit(new BigDecimal("100.00"));
        account.withdraw(new BigDecimal("25.50"));
        assertEquals(new BigDecimal("74.50"), account.getBalance());
    }

    @Test
    void insufficientFundsLeaveBalanceUnchanged() {
        account.deposit(new BigDecimal("10.00"));
        assertThrows(IllegalArgumentException.class,
                () -> account.withdraw(new BigDecimal("20.00")));
        assertEquals(new BigDecimal("10.00"), account.getBalance());
    }

    @Test
    void rejectsNegativeZeroAndFractionalCent() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("-1.00")));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("1.001")));
    }

    @Test
    void cannotCloseNonEmptyAccount() {
        account.deposit(new BigDecimal("5.00"));
        assertThrows(IllegalStateException.class, account::close);
        assertEquals(AccountStatus.OPEN, account.getStatus());
    }

    @Test
    void closedAccountCannotBeUsed() {
        account.close();
        assertEquals(AccountStatus.CLOSED, account.getStatus());
        assertThrows(IllegalStateException.class, () -> account.deposit(BigDecimal.ONE));
        assertThrows(IllegalStateException.class, () -> account.rename("Новое имя"));
    }
}
