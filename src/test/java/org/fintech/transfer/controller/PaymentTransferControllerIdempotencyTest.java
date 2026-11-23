package org.fintech.transfer.controller;

import org.fintech.transfer.error.ErrorResponse;
import org.fintech.transfer.model.IdempotencyKeyEntity;
import org.fintech.transfer.model.TransactionEntity;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.repository.AccountRepository;
import org.fintech.transfer.repository.IdempotencyKeyRepository;
import org.fintech.transfer.repository.TransactionRepository;
import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Example;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

class PaymentTransferControllerIdempotencyTest extends BaseControllerTest {

    private static final String IDEMPOTENCY_KEY = "key-123";

    @Autowired
    AccountRepository accountRepository;

    @Autowired
    TransactionRepository transactionRepository;

    @Autowired
    IdempotencyKeyRepository idempotencyKeyRepository;

    @Test
    @DisplayName("First keyed request succeeds and persists the key with its outcome")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void firstKeyedRequestSucceedsAndPersists() {
        //Arrange
        BigDecimal amount = new BigDecimal("100.00");
        TransferDTO request = buildRequest("account-1", "account-2", amount, "my transfer");

        //ACT
        ResponseEntity<Void> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        }, Map.of("Idempotency-Key", IDEMPOTENCY_KEY));

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(NO_CONTENT)));
        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(new BigDecimal("9900.00"))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(new BigDecimal("10100.00"))));
        assertThat(findTransactions("account-1", "account-2", amount, "my transfer"), hasSize(1));

        IdempotencyKeyEntity key = idempotencyKeyRepository.findById(IDEMPOTENCY_KEY).orElseThrow();
        assertThat(key.getSenderAccountId(), is(equalTo("account-1")));
        assertThat(key.getRecipientAccountId(), is(equalTo("account-2")));
        assertThat(key.getAmount(), is(comparesEqualTo(amount)));
        assertThat(key.getStatus(), is(equalTo("SUCCESS")));
    }

    @Test
    @DisplayName("Replaying the same key with the identical body returns 204 without moving money twice")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void replaySameKeySamePayloadReturns204() {
        //Arrange
        BigDecimal amount = new BigDecimal("100.00");
        TransferDTO request = buildRequest("account-1", "account-2", amount, "my transfer");

        //ACT
        ResponseEntity<Void> first = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        }, Map.of("Idempotency-Key", IDEMPOTENCY_KEY));
        ResponseEntity<Void> replay = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        }, Map.of("Idempotency-Key", IDEMPOTENCY_KEY));

        //Assert
        assertThat(first.getStatusCode(), is(equalTo(NO_CONTENT)));
        assertThat(replay.getStatusCode(), is(equalTo(NO_CONTENT)));
        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(new BigDecimal("9900.00"))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(new BigDecimal("10100.00"))));
        assertThat(findTransactions("account-1", "account-2", amount, "my transfer"), hasSize(1));
        assertThat(idempotencyKeyRepository.count(), is(1L));
    }

    @Test
    @DisplayName("Resending the same key with a different payload conflicts with 409")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void sameKeyDifferentPayloadConflicts() {
        //Arrange
        BigDecimal amount = new BigDecimal("100.00");
        TransferDTO request = buildRequest("account-1", "account-2", amount, "my transfer");

        //ACT
        makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        }, Map.of("Idempotency-Key", IDEMPOTENCY_KEY));
        ResponseEntity<ErrorResponse> conflict = makePostRequest("/transfer",
                buildRequest("account-1", "account-2", new BigDecimal("250.00"), "my transfer"),
                new ParameterizedTypeReference<>() {
                }, Map.of("Idempotency-Key", IDEMPOTENCY_KEY));

        //Assert
        assertThat(conflict.getStatusCode(), is(equalTo(CONFLICT)));
        assertThat(conflict.getBody(), is(notNullValue()));
        assertThat(conflict.getBody().getCode(), is(equalTo("TRNSFR-0123")));
        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(new BigDecimal("9900.00"))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(new BigDecimal("10100.00"))));
        assertThat(findTransactions("account-1", "account-2", amount, "my transfer"), hasSize(1));
    }

    @Test
    @DisplayName("Concurrent requests with the same key resolve to a single transfer")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void concurrentSameKeyResolvesToOneTransfer() throws ExecutionException, InterruptedException {
        //Arrange
        BigDecimal amount = new BigDecimal("100.00");
        TransferDTO request = buildRequest("account-1", "account-2", amount, "my transfer");
        Map<String, String> headers = Map.of("Idempotency-Key", IDEMPOTENCY_KEY);

        //ACT
        List<CompletableFuture<ResponseEntity<Void>>> completableFutureList = new ArrayList<>();
        try (ExecutorService executorService = Executors.newFixedThreadPool(2)) {
            for (int i = 0; i < 2; i++) {
                CompletableFuture<ResponseEntity<Void>> completableFuture = CompletableFuture.supplyAsync(() -> makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
                }, headers), executorService);
                completableFutureList.add(completableFuture);
            }
        }
        CompletableFuture.allOf(completableFutureList.toArray(CompletableFuture[]::new)).get();

        //Assert
        for (CompletableFuture<ResponseEntity<Void>> completableFuture : completableFutureList) {
            assertThat(completableFuture.get().getStatusCode(), is(equalTo(NO_CONTENT)));
        }
        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(new BigDecimal("9900.00"))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(new BigDecimal("10100.00"))));
        assertThat(findTransactions("account-1", "account-2", amount, "my transfer"), hasSize(1));
        assertThat(idempotencyKeyRepository.count(), is(1L));
    }

    @Test
    @DisplayName("Requests without an idempotency key move money every time")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void noKeyMovesMoneyTwice() {
        //Arrange
        BigDecimal amount = new BigDecimal("100.00");
        TransferDTO request = buildRequest("account-1", "account-2", amount, "my transfer");

        //ACT
        ResponseEntity<Void> first = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });
        ResponseEntity<Void> second = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });

        //Assert
        assertThat(first.getStatusCode(), is(equalTo(NO_CONTENT)));
        assertThat(second.getStatusCode(), is(equalTo(NO_CONTENT)));
        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(new BigDecimal("9800.00"))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(new BigDecimal("10200.00"))));
        assertThat(findTransactions("account-1", "account-2", amount, "my transfer"), hasSize(2));
        assertThat(idempotencyKeyRepository.count(), is(0L));
    }

    @Test
    @DisplayName("A keyed request that fails persists nothing and the retry is processed normally")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void failedKeyedRequestPersistsNothingAndRetries() {
        //Arrange
        TransferDTO request = buildRequest("account-1", "account-2", new BigDecimal("100000.00"), "my transfer");
        Map<String, String> headers = Map.of("Idempotency-Key", IDEMPOTENCY_KEY);

        //ACT
        ResponseEntity<ErrorResponse> first = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        }, headers);
        ResponseEntity<ErrorResponse> retry = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        }, headers);

        //Assert
        assertThat(first.getStatusCode(), is(equalTo(CONFLICT)));
        assertThat(first.getBody(), is(notNullValue()));
        assertThat(first.getBody().getCode(), is(equalTo("TRNSFR-0122")));
        assertThat(retry.getStatusCode(), is(equalTo(CONFLICT)));
        assertThat(retry.getBody(), is(notNullValue()));
        assertThat(retry.getBody().getCode(), is(equalTo("TRNSFR-0122")));
        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(new BigDecimal("10000.00"))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(new BigDecimal("10000.00"))));
        assertThat(idempotencyKeyRepository.count(), is(0L));
        assertThat(transactionRepository.findAll(), is(empty()));
    }

    private TransferDTO buildRequest(String sender, String recipient, BigDecimal amount, String description) {
        return TransferDTO.builder()
                .senderAccountId(sender)
                .recipientAccountId(recipient)
                .amount(amount)
                .description(description)
                .build();
    }

    private BigDecimal getBalanceForAccount(String accountId) {
        return accountRepository.findById(accountId).orElseThrow().getBalance();
    }

    private List<TransactionEntity> findTransactions(String sender, String recipient, BigDecimal amount, String description) {
        return transactionRepository.findAll(Example.of(TransactionEntity.builder()
                .senderAccountId(sender)
                .recipientAccountId(recipient)
                .amount(amount)
                .description(description)
                .build()));
    }

}
