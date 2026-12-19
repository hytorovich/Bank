package ru.learning.bank.dto.transaction;

import ru.learning.bank.entities.TransactionType;
import ru.learning.bank.entities.TransactionStatus;
import java.time.Instant;
import java.math.BigDecimal;

public record TransactionResponse(
        Long id, Long fromAccountId, Long toAccountId, BigDecimal amount,
        TransactionType type, TransactionStatus status, Instant createdAt
) {}
