package ru.learning.bank.entities;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void depositHasOnlyReceivingAccount() {
        Client client = new Client("Иван", "ivan@example.test", 25, "hash");
        Account account = client.openAccount("Счёт");
        Transaction transaction = new Transaction(null, account, BigDecimal.TEN,
                TransactionType.DEPOSIT, Instant.EPOCH);
        assertNull(transaction.getFromAccount());
        assertSame(account, transaction.getToAccount());
        assertEquals(TransactionStatus.SUCCESS, transaction.getStatus());
        assertEquals(Instant.EPOCH, transaction.getCreatedAt());
    }

    @Test
    void transferToSameAccountIsRejected() {
        Client client = new Client("Иван", "ivan@example.test", 25, "hash");
        Account account = client.openAccount("Счёт");
        assertThrows(IllegalArgumentException.class, () -> new Transaction(account, account,
                BigDecimal.TEN, TransactionType.TRANSFER, Instant.EPOCH));
    }

    @Test
    void invalidTransactionPartiesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction(null, null,
                BigDecimal.TEN, TransactionType.WITHDRAW, Instant.EPOCH));
    }
}
