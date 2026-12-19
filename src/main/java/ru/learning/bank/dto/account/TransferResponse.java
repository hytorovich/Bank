package ru.learning.bank.dto.account;

import ru.learning.bank.dto.transaction.TransactionResponse;

public record TransferResponse(
        AccountResponse fromAccount,
        AccountResponse toAccount,
        TransactionResponse transaction
) {}
