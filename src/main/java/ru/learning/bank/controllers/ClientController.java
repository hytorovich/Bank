package ru.learning.bank.controllers;

import ru.learning.bank.dto.account.AccountResponse;
import ru.learning.bank.dto.client.ClientRequest;
import ru.learning.bank.dto.client.ClientResponse;
import ru.learning.bank.dto.client.ClientUpdateRequest;
import ru.learning.bank.dto.common.PageResponse;
import ru.learning.bank.dto.transaction.TransactionResponse;

import ru.learning.bank.services.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse create(@Valid @RequestBody ClientRequest request) {
        return service.create(request);
    }

    @GetMapping
    public PageResponse<ClientResponse> getAll(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return service.getAll(page, size);
    }

    @GetMapping("/{id}")
    public ClientResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PatchMapping("/{id}")
    public ClientResponse update(@PathVariable Long id, @Valid @RequestBody ClientUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/{id}/accounts")
    public List<AccountResponse> getAccounts(@PathVariable Long id) {
        return service.getAccounts(id);
    }

    @GetMapping("/{id}/accounts/{accountId}")
    public AccountResponse getAccount(@PathVariable Long id, @PathVariable Long accountId) {
        return service.getAccount(id, accountId);
    }

    @GetMapping("/{id}/transactions")
    public PageResponse<TransactionResponse> getTransactions(@PathVariable Long id,
                                                            @RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "20") int size) {
        return service.getTransactions(id, page, size);
    }
}
