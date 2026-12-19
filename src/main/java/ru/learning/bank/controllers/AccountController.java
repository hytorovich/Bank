package ru.learning.bank.controllers;

import ru.learning.bank.dto.account.AccountCreateRequest;
import ru.learning.bank.dto.account.AccountResponse;
import ru.learning.bank.dto.account.AccountUpdateRequest;
import ru.learning.bank.dto.account.AmountRequest;
import ru.learning.bank.dto.account.OperationResponse;
import ru.learning.bank.dto.account.TransferRequest;
import ru.learning.bank.dto.account.TransferResponse;
import ru.learning.bank.dto.common.PageResponse;
import ru.learning.bank.dto.transaction.TransactionResponse;

import ru.learning.bank.services.AccountService;
import ru.learning.bank.services.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService service;
    private final TransactionService transactionService;

    public AccountController(AccountService service, TransactionService transactionService) {
        this.service = service;
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Valid @RequestBody AccountCreateRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    public AccountResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PatchMapping("/{id}")
    public AccountResponse update(@PathVariable Long id, @Valid @RequestBody AccountUpdateRequest request) {
        return service.update(id, request);
    }

    // DELETE удаляет счёт из активного использования, а не физически из SQL.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@PathVariable Long id) {
        service.close(id);
    }

    @PostMapping("/{id}/deposit")
    public OperationResponse deposit(@PathVariable Long id, @Valid @RequestBody AmountRequest request) {
        return service.deposit(id, request);
    }

    @PostMapping("/{id}/withdraw")
    public OperationResponse withdraw(@PathVariable Long id, @Valid @RequestBody AmountRequest request) {
        return service.withdraw(id, request);
    }

    @PostMapping("/{id}/transfer")
    public TransferResponse transfer(@PathVariable Long id, @Valid @RequestBody TransferRequest request) {
        return service.transfer(id, request);
    }

    @GetMapping("/{id}/transactions")
    public PageResponse<TransactionResponse> getTransactions(@PathVariable Long id,
                                                            @RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "20") int size) {
        return transactionService.getAccountTransactions(id, page, size);
    }
}
