package ru.learning.bank.services;

import ru.learning.bank.dto.account.AccountResponse;
import ru.learning.bank.dto.client.ClientRequest;
import ru.learning.bank.dto.client.ClientResponse;
import ru.learning.bank.dto.client.ClientUpdateRequest;
import ru.learning.bank.dto.common.PageResponse;
import ru.learning.bank.dto.transaction.TransactionResponse;

import ru.learning.bank.entities.*;
import ru.learning.bank.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.Sort;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    public ClientService(ClientRepository clientRepository, AccountRepository accountRepository,
                         TransactionRepository transactionRepository, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ClientResponse create(ClientRequest request) {
        String email = normalizeEmail(request.email());
        if (clientRepository.existsByEmail(email)) {
            throw new IllegalStateException("Email уже занят");
        }
        if (request.password() == null || request.password().isBlank()
                || request.password().length() < 8
                || request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Пароль: минимум 8 символов и максимум 72 байта UTF-8");
        }
        Client client = new Client(request.name(), email, request.age(),
                passwordEncoder.encode(request.password()));
        return ResponseMapper.client(clientRepository.save(client));
    }

    public ClientResponse get(Long id) {
        return ResponseMapper.client(findClient(id));
    }

    public PageResponse<ClientResponse> getAll(int page, int size) {
        return PageResponse.from(clientRepository
                .findAll(PageRequests.of(page, size).withSort(Sort.by("id")))
                .map(ResponseMapper::client));
    }

    @Transactional
    public ClientResponse update(Long id, ClientUpdateRequest request) {
        Client client = findClient(id);

        if (request.name() != null) {
            client.setName(request.name());
        }
        if (request.email() != null) {
            String email = normalizeEmail(request.email());
            if (clientRepository.existsByEmailAndIdNot(email, id)) {
                throw new IllegalStateException("Email уже занят");
            }
            client.setEmail(email);
        }
        if (request.age() != null) {
            client.setAge(request.age());
        }
        // save() не нужен: managed Entity + dirty checking при commit.
        return ResponseMapper.client(client);
    }

    @Transactional
    public void delete(Long id) {
        Client client = findClient(id);
        if (accountRepository.existsByClient_Id(id)) {
            throw new IllegalStateException("У клиента есть счета; история должна сохраниться");
        }
        clientRepository.delete(client);
    }

    public List<AccountResponse> getAccounts(Long clientId) {
        findClient(clientId);
        return accountRepository.findAllByClient_IdOrderById(clientId)
                .stream().map(ResponseMapper::account).toList();
    }

    public AccountResponse getAccount(Long clientId, Long accountId) {
        findClient(clientId);
        Account account = accountRepository.findByIdAndClient_Id(accountId, clientId)
                .orElseThrow(() -> new NoSuchElementException("Счёт клиента не найден"));
        return ResponseMapper.account(account);
    }

    public PageResponse<TransactionResponse> getTransactions(Long clientId, int page, int size) {
        findClient(clientId);
        return PageResponse.from(transactionRepository.findAllByClientId(
                clientId, PageRequests.of(page, size)).map(ResponseMapper::transaction));
    }

    private Client findClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Клиент не найден"));
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email обязателен");
        }
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
