package ru.learning.bank.dto.account;

import ru.learning.bank.dto.transaction.TransactionResponse;

public record OperationResponse(
        AccountResponse account,
        TransactionResponse transaction
) {}
