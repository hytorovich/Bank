package ru.learning.bank.dto.account;

import ru.learning.bank.entities.AccountStatus;
import java.math.BigDecimal;

public record AccountResponse(
        Long id, Long clientId, String name, BigDecimal balance, AccountStatus status
) {}
