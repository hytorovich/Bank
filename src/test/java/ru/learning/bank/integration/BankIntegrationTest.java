package ru.learning.bank.integration;

import ru.learning.bank.dto.account.AccountCreateRequest;
import ru.learning.bank.dto.account.AmountRequest;
import ru.learning.bank.dto.account.TransferRequest;
import ru.learning.bank.dto.account.TransferResponse;
import ru.learning.bank.dto.client.ClientRequest;
import ru.learning.bank.dto.client.ClientResponse;
import ru.learning.bank.dto.common.PageResponse;
import ru.learning.bank.dto.transaction.TransactionResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import ru.learning.bank.entities.*;
import ru.learning.bank.services.*;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfEnvironmentVariable(named = "BANK_IT_ENABLED", matches = "true")
class BankIntegrationTest {

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> required("BANK_TEST_DB_URL"));
        registry.add("spring.datasource.username", () -> required("BANK_TEST_DB_USER"));
        registry.add("spring.datasource.password", () -> required("BANK_TEST_DB_PASSWORD"));
    }

    private static String required(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set " + key + " for a separate disposable test database");
        }
        return value;
    }

    @Autowired ClientService clients;
    @Autowired AccountService accounts;
    @Autowired TransactionService transactions;
    @LocalServerPort int port;

    @Test
    void transferAndHistoryArePersisted() {
        ClientResponse sender = newClient();
        ClientResponse receiver = newClient();
        Long from = accounts.create(new AccountCreateRequest(sender.id(), "Sender")).id();
        Long to = accounts.create(new AccountCreateRequest(receiver.id(), "Receiver")).id();

        accounts.deposit(from, new AmountRequest(new BigDecimal("100.00")));
        TransferResponse transfer = accounts.transfer(from, new TransferRequest(to, new BigDecimal("40.00")));
        accounts.withdraw(to, new AmountRequest(new BigDecimal("10.00")));

        assertEquals(new BigDecimal("60.00"), accounts.get(from).balance());
        assertEquals(new BigDecimal("30.00"), accounts.get(to).balance());
        assertEquals(TransactionStatus.SUCCESS, transactions.get(transfer.transaction().id()).status());

        PageResponse<TransactionResponse> senderHistory = clients.getTransactions(sender.id(), 0, 1);
        assertEquals(2, senderHistory.totalElements());
        assertEquals(1, senderHistory.content().size());
        assertEquals(transfer.transaction().id(), senderHistory.content().getFirst().id());
        assertEquals(2, clients.getTransactions(receiver.id(), 0, 10).totalElements());
        assertEquals(2, transactions.getAccountTransactions(to, 0, 10).totalElements());
    }

    @Test
    void rejectedTransferRollsBackSenderDebit() {
        Long clientId = newClient().id();
        Long from = accounts.create(new AccountCreateRequest(clientId, "From")).id();
        Long to = accounts.create(new AccountCreateRequest(clientId, "To")).id();
        accounts.deposit(from, new AmountRequest(new BigDecimal("100.00")));
        accounts.close(to);

        assertThrows(IllegalStateException.class,
                () -> accounts.transfer(from, new TransferRequest(to, new BigDecimal("40.00"))));

        assertEquals(new BigDecimal("100.00"), accounts.get(from).balance());
        assertEquals(new BigDecimal("0.00"), accounts.get(to).balance());
        assertEquals(1, clients.getTransactions(clientId, 0, 10).totalElements());
    }

    @Test
    void concurrentWithdrawalsCannotOverspend() throws Exception {
        Long clientId = newClient().id();
        Long id = accounts.create(new AccountCreateRequest(clientId, "Parallel")).id();
        accounts.deposit(id, new AmountRequest(new BigDecimal("100.00")));
        CountDownLatch start = new CountDownLatch(1);
        Callable<Boolean> withdraw = () -> {
            start.await();
            try {
                accounts.withdraw(id, new AmountRequest(new BigDecimal("80.00")));
                return true;
            } catch (IllegalArgumentException ex) {
                return false;
            }
        };
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<Boolean> first = executor.submit(withdraw);
            Future<Boolean> second = executor.submit(withdraw);
            start.countDown();
            assertNotEquals(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS));
        }
        assertEquals(new BigDecimal("20.00"), accounts.get(id).balance());
        assertEquals(2, clients.getTransactions(clientId, 0, 10).totalElements());
    }

    @Test
    void httpValidationAndCreationWork() throws Exception {
        HttpClient http = HttpClient.newHttpClient();
        URI uri = URI.create("http://127.0.0.1:" + port + "/clients");
        HttpResponse<String> bad = http.send(HttpRequest.newBuilder(uri)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{}")).build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(400, bad.statusCode());

        String email = UUID.randomUUID() + "@example.test";
        String json = """
                {"name":"HTTP","email":"%s","age":25,"password":"testpassword"}
                """.formatted(email);
        HttpResponse<String> created = http.send(HttpRequest.newBuilder(uri)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(201, created.statusCode());
        assertTrue(created.body().contains(email));
        assertFalse(created.body().contains("password"));
        assertFalse(created.body().contains("testpassword"));
    }

    private ClientResponse newClient() {
        return clients.create(new ClientRequest("Test", UUID.randomUUID() + "@example.test", 25, "testpassword"));
    }
}
