package ru.learning.bank.services;

import ru.learning.bank.dto.account.AccountCreateRequest;
import ru.learning.bank.dto.account.AccountResponse;
import ru.learning.bank.dto.account.AccountUpdateRequest;
import ru.learning.bank.dto.account.AmountRequest;
import ru.learning.bank.dto.account.OperationResponse;
import ru.learning.bank.dto.account.TransferRequest;
import ru.learning.bank.dto.account.TransferResponse;

import ru.learning.bank.entities.*;
import ru.learning.bank.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;
    private final TransactionRepository transactionRepository;
    private final Clock clock;

    public AccountService(AccountRepository accountRepository, ClientRepository clientRepository,
                          TransactionRepository transactionRepository, Clock clock) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
        this.transactionRepository = transactionRepository;
        this.clock = clock;
    }

    @Transactional
    public AccountResponse create(AccountCreateRequest request) {
        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new NoSuchElementException("Клиент не найден"));
        String name = request.name() == null ? "Основной счёт" : request.name();
        Account account = client.openAccount(name);
        return ResponseMapper.account(accountRepository.save(account));
    }

    public AccountResponse get(Long id) {
        return ResponseMapper.account(findAccount(id));
    }

    @Transactional
    public AccountResponse update(Long id, AccountUpdateRequest request) {
        Account account = findLockedAccount(id);
        account.rename(request.name());
        return ResponseMapper.account(account);
    }

    @Transactional
    public void close(Long id) {
        findLockedAccount(id).close();
    }

    @Transactional
    public OperationResponse deposit(Long id, AmountRequest request) {
        Account account = findLockedAccount(id);
        account.deposit(request.amount());
        Transaction transaction = saveTransaction(null, account, request.amount(), TransactionType.DEPOSIT);
        return new OperationResponse(ResponseMapper.account(account), ResponseMapper.transaction(transaction));
    }

    @Transactional
    public OperationResponse withdraw(Long id, AmountRequest request) {
        Account account = findLockedAccount(id);
        account.withdraw(request.amount());
        Transaction transaction = saveTransaction(account, null, request.amount(), TransactionType.WITHDRAW);
        return new OperationResponse(ResponseMapper.account(account), ResponseMapper.transaction(transaction));
    }

    @Transactional
    public TransferResponse transfer(Long fromId, TransferRequest request) {
        Long toId = request.toAccountId();
        if (toId == null || Objects.equals(fromId, toId)) {
            throw new IllegalArgumentException("Счета отправителя и получателя должны различаться");
        }

        // Единый порядок блокировок снижает риск deadlock при встречных переводах.
        Account first = findLockedAccount(Math.min(fromId, toId));
        Account second = findLockedAccount(Math.max(fromId, toId));

        Account from = first.getId().equals(fromId) ? first : second;
        Account to = first.getId().equals(toId) ? first : second;
        from.withdraw(request.amount());
        to.deposit(request.amount());

        // Если любое действие упадёт, Spring откатит оба изменения и запись истории.
        Transaction transaction = saveTransaction(from, to, request.amount(), TransactionType.TRANSFER);
        return new TransferResponse(ResponseMapper.account(from), ResponseMapper.account(to),
                ResponseMapper.transaction(transaction));
    }

    private Transaction saveTransaction(Account from, Account to, BigDecimal amount, TransactionType type) {
        return transactionRepository.save(new Transaction(from, to, amount, type, Instant.now(clock)));
    }

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Счёт не найден"));
    }

    private Account findLockedAccount(Long id) {
        return accountRepository.findLockedById(id)
                .orElseThrow(() -> new NoSuchElementException("Счёт не найден"));
    }
}
