package ru.learning.bank.services;

import ru.learning.bank.dto.client.ClientRequest;
import ru.learning.bank.dto.client.ClientResponse;
import ru.learning.bank.dto.client.ClientUpdateRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.learning.bank.entities.Client;
import ru.learning.bank.repositories.*;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class ClientServiceTest {

    private ClientRepository clients;
    private AccountRepository accounts;
    private PasswordEncoder encoder;
    private ClientService service;

    @BeforeEach
    void setUp() {
        clients = mock(ClientRepository.class);
        accounts = mock(AccountRepository.class);
        encoder = mock(PasswordEncoder.class);
        service = new ClientService(clients, accounts, mock(TransactionRepository.class), encoder);
    }

    @Test
    void duplicateEmailIsRejectedBeforeSave() {
        when(clients.existsByEmail("ivan@example.test")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.create(
                new ClientRequest("Иван", "Ivan@Example.Test", 25, "testpassword")));
        verify(clients, never()).save(any(Client.class));
        verifyNoInteractions(encoder);
    }

    @Test
    void updatingNameDoesNotCallSave() {
        Client client = new Client("Иван", "ivan@example.test", 25, "hash");
        when(clients.findById(1L)).thenReturn(Optional.of(client));
        ClientResponse response = service.update(1L, new ClientUpdateRequest("Пётр", null, null));
        assertEquals("Пётр", response.name());
        assertEquals("ivan@example.test", response.email());
        verify(clients, never()).save(any(Client.class));
    }

    @Test
    void deletingClientWithAccountsIsRejected() {
        when(clients.findById(1L)).thenReturn(Optional.of(
                new Client("Иван", "ivan@example.test", 25, "hash")));
        when(accounts.existsByClient_Id(1L)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.delete(1L));
        verify(clients, never()).delete(any(Client.class));
    }

    @Test
    void getMissingClientThrows() {
        when(clients.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.get(99L));
    }
}
