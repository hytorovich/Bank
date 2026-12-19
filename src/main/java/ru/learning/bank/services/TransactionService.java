package ru.learning.bank.services;

import ru.learning.bank.dto.common.PageResponse;
import ru.learning.bank.dto.transaction.TransactionResponse;

import ru.learning.bank.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(TransactionRepository transactionRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    public TransactionResponse get(Long id) {
        return transactionRepository.findById(id)
                .map(ResponseMapper::transaction)
                .orElseThrow(() -> new NoSuchElementException("Операция не найдена"));
    }

    public PageResponse<TransactionResponse> getAccountTransactions(Long accountId, int page, int size) {
        if (!accountRepository.existsById(accountId)) {
            throw new NoSuchElementException("Счёт не найден");
        }
        return PageResponse.from(transactionRepository
                .findAllByFromAccount_IdOrToAccount_IdOrderByCreatedAtDescIdDesc(
                        accountId, accountId, PageRequests.of(page, size))
                .map(ResponseMapper::transaction));
    }
}
