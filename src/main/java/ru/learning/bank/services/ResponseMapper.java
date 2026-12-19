package ru.learning.bank.services;

import ru.learning.bank.dto.account.AccountResponse;
import ru.learning.bank.dto.client.ClientResponse;
import ru.learning.bank.dto.transaction.TransactionResponse;

import ru.learning.bank.entities.*;

// Преобразования общие для сервисов; отдельный фреймворк маппинга не нужен.
final class ResponseMapper {

    private ResponseMapper() {}

    static ClientResponse client(Client client) {
        return new ClientResponse(client.getId(), client.getName(),
                client.getEmail(), client.getAge());
    }

    static AccountResponse account(Account account) {
        return new AccountResponse(account.getId(), account.getClient().getId(),
                account.getName(), account.getBalance(), account.getStatus());
    }

    static TransactionResponse transaction(Transaction transaction) {
        return new TransactionResponse(transaction.getId(),
                transaction.getFromAccount() == null ? null : transaction.getFromAccount().getId(),
                transaction.getToAccount() == null ? null : transaction.getToAccount().getId(),
                transaction.getAmount(), transaction.getType(),
                transaction.getStatus(), transaction.getCreatedAt());
    }
}
