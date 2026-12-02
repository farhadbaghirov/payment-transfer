package org.fintech.transfer.controller;

import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.repository.AccountRepository;
import org.fintech.transfer.util.BaseControllerTest;
import org.fintech.transfer.util.Request;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;


class PaymentTransferControllerConcurrentTest extends BaseControllerTest {

    @Autowired
    AccountRepository accountRepository;


    @Test
    @DisplayName("Concurrent Transfers Between Two Account('account-1' sends to 'account-2') ")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void concurrentTransfersBetweenTwoAccount() throws ExecutionException, InterruptedException {
        //Arrange
        int concurrentRequests = 1000;
        BigDecimal amount = new BigDecimal("1.5");
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-2")
                .amount(amount)
                .description("my transfer")
                .build();

        //ACT
        List<CompletableFuture<ResponseEntity<TransactionDTO>>> completableFutureList = new ArrayList<>();
        try (ExecutorService executorService = Executors.newFixedThreadPool(Math.max(Runtime.getRuntime().availableProcessors() - 1, 1))) {
            for (int i = 0; i < concurrentRequests; i++) {
                CompletableFuture<ResponseEntity<TransactionDTO>> completableFuture = CompletableFuture.supplyAsync(() -> makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
                }), executorService);
                completableFutureList.add(completableFuture);
            }
        }
        CompletableFuture.allOf(completableFutureList.toArray(CompletableFuture[]::new)).get();


        //Assert
        for (CompletableFuture<ResponseEntity<TransactionDTO>> completableFuture : completableFutureList) {
            ResponseEntity<TransactionDTO> responseEntity = completableFuture.get();
            assertThat(responseEntity.getStatusCode(), is(equalTo(CREATED)));
        }
        //Assert
        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(new BigDecimal("8500.00"))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(new BigDecimal("11500.00"))));


    }


    @Test
    @DisplayName("Concurrent Transfers from the Same Sender Account('account-1' sends to different accounts )")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void concurrentTransfersFromTheSameSenderAccount() throws ExecutionException, InterruptedException {

        //Arrange
        Map<String, Map<String, Pair<Integer, BigDecimal>>> map = Map.of("account-1",
                Map.of("account-2", Pair.of(100, new BigDecimal("1.5")),
                        "account-3", Pair.of(100, new BigDecimal("1.5")),
                        "account-4", Pair.of(100, new BigDecimal("1.5")),
                        "account-5", Pair.of(100, new BigDecimal("1.5")),
                        "account-6", Pair.of(100, new BigDecimal("1.5")),
                        "account-7", Pair.of(100, new BigDecimal("1.5")),
                        "account-8", Pair.of(100, new BigDecimal("1.5")),
                        "account-9", Pair.of(100, new BigDecimal("1.5")),
                        "account-10", Pair.of(100, new BigDecimal("1.5")))
        );

        List<Request> requests = convertToListOfRequest(map);
        //we can shuffle the requests list to be more certain regarding concurrency
        //because we want to simulate more real concurrent transfers , like there is no order in requests.
        Collections.shuffle(requests);


        //ACT
        List<CompletableFuture<ResponseEntity<TransactionDTO>>> completableFutureList = new ArrayList<>();
        try (ExecutorService executorService = Executors.newFixedThreadPool(Math.max(Runtime.getRuntime().availableProcessors() - 1, 1))) {

            for (Request request : requests) {
                TransferDTO transferDTO = TransferDTO.builder()
                        .senderAccountId(request.getSenderAccountId())
                        .recipientAccountId(request.getRecipientAccountId())
                        .amount(request.getAmount())
                        .description("my transfer desc")
                        .build();
                CompletableFuture<ResponseEntity<TransactionDTO>> completableFuture = CompletableFuture.supplyAsync(() -> makePostRequest("/transfer", transferDTO, new ParameterizedTypeReference<>() {
                }), executorService);
                completableFutureList.add(completableFuture);
            }
        }
        CompletableFuture.allOf(completableFutureList.toArray(CompletableFuture[]::new)).get();


        //Assert
        for (CompletableFuture<ResponseEntity<TransactionDTO>> completableFuture : completableFutureList) {
            ResponseEntity<TransactionDTO> responseEntity = completableFuture.get();
            assertThat(responseEntity.getStatusCode(), is(equalTo(CREATED)));
        }

        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(BigDecimal.valueOf(10000).subtract(BigDecimal.valueOf(1.5 * 100 * 9)))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(BigDecimal.valueOf(10000).add(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-3"), is(comparesEqualTo(BigDecimal.valueOf(10000).add(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-4"), is(comparesEqualTo(BigDecimal.valueOf(10000).add(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-5"), is(comparesEqualTo(BigDecimal.valueOf(10000).add(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-6"), is(comparesEqualTo(BigDecimal.valueOf(10000).add(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-7"), is(comparesEqualTo(BigDecimal.valueOf(10000).add(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-8"), is(comparesEqualTo(BigDecimal.valueOf(10000).add(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-9"), is(comparesEqualTo(BigDecimal.valueOf(10000).add(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-10"), is(comparesEqualTo(BigDecimal.valueOf(10000).add(BigDecimal.valueOf(1.5 * 100)))));
    }


    @Test
    @DisplayName("Concurrent Transfers to the Same Recipient Account(different accounts send to 'account-1')")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void concurrentTransfersToTheSameRecipientAccount() throws ExecutionException, InterruptedException {

        //Arrange
        Map<String, Map<String, Pair<Integer, BigDecimal>>> map = Map.of(
                "account-2", Map.of("account-1", Pair.of(100, new BigDecimal("1.5"))),
                "account-3", Map.of("account-1", Pair.of(100, new BigDecimal("1.5"))),
                "account-4", Map.of("account-1", Pair.of(100, new BigDecimal("1.5"))),
                "account-5", Map.of("account-1", Pair.of(100, new BigDecimal("1.5"))),
                "account-6", Map.of("account-1", Pair.of(100, new BigDecimal("1.5"))),
                "account-7", Map.of("account-1", Pair.of(100, new BigDecimal("1.5"))),
                "account-8", Map.of("account-1", Pair.of(100, new BigDecimal("1.5"))),
                "account-9", Map.of("account-1", Pair.of(100, new BigDecimal("1.5"))),
                "account-10", Map.of("account-1", Pair.of(100, new BigDecimal("1.5")))
        );

        List<Request> requests = convertToListOfRequest(map);
        //we can shuffle the requests list to be more certain regarding concurrency
        //because we want to simulate more real concurrent transfers , like there is no order in requests.
        Collections.shuffle(requests);


        //ACT
        List<CompletableFuture<ResponseEntity<TransactionDTO>>> completableFutureList = new ArrayList<>();
        try (ExecutorService executorService = Executors.newFixedThreadPool(Math.max(Runtime.getRuntime().availableProcessors() - 1, 1))) {

            for (Request request : requests) {
                TransferDTO transferDTO = TransferDTO.builder()
                        .senderAccountId(request.getSenderAccountId())
                        .recipientAccountId(request.getRecipientAccountId())
                        .amount(request.getAmount())
                        .description("my transfer desc")
                        .build();
                CompletableFuture<ResponseEntity<TransactionDTO>> completableFuture = CompletableFuture.supplyAsync(() -> makePostRequest("/transfer", transferDTO, new ParameterizedTypeReference<>() {
                }), executorService);
                completableFutureList.add(completableFuture);
            }
        }
        CompletableFuture.allOf(completableFutureList.toArray(CompletableFuture[]::new)).get();


        //Assert
        for (CompletableFuture<ResponseEntity<TransactionDTO>> completableFuture : completableFutureList) {
            ResponseEntity<TransactionDTO> responseEntity = completableFuture.get();
            assertThat(responseEntity.getStatusCode(), is(equalTo(CREATED)));
        }

        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(BigDecimal.valueOf(10000).add(BigDecimal.valueOf(1.5 * 100 * 9)))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(BigDecimal.valueOf(10000).subtract(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-3"), is(comparesEqualTo(BigDecimal.valueOf(10000).subtract(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-4"), is(comparesEqualTo(BigDecimal.valueOf(10000).subtract(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-5"), is(comparesEqualTo(BigDecimal.valueOf(10000).subtract(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-6"), is(comparesEqualTo(BigDecimal.valueOf(10000).subtract(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-7"), is(comparesEqualTo(BigDecimal.valueOf(10000).subtract(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-8"), is(comparesEqualTo(BigDecimal.valueOf(10000).subtract(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-9"), is(comparesEqualTo(BigDecimal.valueOf(10000).subtract(BigDecimal.valueOf(1.5 * 100)))));
        assertThat(getBalanceForAccount("account-10"), is(comparesEqualTo(BigDecimal.valueOf(10000).subtract(BigDecimal.valueOf(1.5 * 100)))));
    }




    private BigDecimal getBalanceForAccount(String accountId) {
        return accountRepository.findById(accountId).orElseThrow().getBalance();
    }

    private List<Request> convertToListOfRequest(Map<String, Map<String, Pair<Integer, BigDecimal>>> map) {
        //convert  map to the list of request
        return map.entrySet()
                .stream()
                .flatMap(entry -> {
                    String senderId = entry.getKey();
                    Map<String, Pair<Integer, BigDecimal>> recipientMapBySender = entry.getValue();
                    return recipientMapBySender
                            .entrySet()
                            .stream()
                            .flatMap(recipientEntry -> {
                                String recipientId = recipientEntry.getKey();
                                Pair<Integer, BigDecimal> operationCountAndAmountPair = recipientEntry.getValue();
                                Integer operationCount = operationCountAndAmountPair.getFirst();
                                BigDecimal transferAmount = operationCountAndAmountPair.getSecond();
                                return Stream.generate(() -> new Request(senderId, recipientId, transferAmount))
                                        .limit(operationCount);
                            });
                }).collect(Collectors.toList());
    }




    @Test
    @DisplayName("Concurrent Transfers with Insufficient Funds")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void concurrentTransfersWithInsufficientFunds() throws ExecutionException, InterruptedException {
        //Arrange
        int concurrentRequests = 15_000;
        BigDecimal amount = new BigDecimal("1.0");
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-2")
                .amount(amount)
                .description("my transfer")
                .build();

        //ACT
        List<CompletableFuture<ResponseEntity<TransactionDTO>>> completableFutureList = new ArrayList<>();
        try (ExecutorService executorService = Executors.newFixedThreadPool(Math.max(Runtime.getRuntime().availableProcessors() - 1, 1))) {
            for (int i = 0; i < concurrentRequests; i++) {
                CompletableFuture<ResponseEntity<TransactionDTO>> completableFuture = CompletableFuture.supplyAsync(() -> makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
                }), executorService);
                completableFutureList.add(completableFuture);
            }
        }
        CompletableFuture.allOf(completableFutureList.toArray(CompletableFuture[]::new)).get();


        //Assert
        Map<HttpStatusCode, List<ResponseEntity<TransactionDTO>>> responsesByHttpStatusCode = completableFutureList.stream().map(PaymentTransferControllerConcurrentTest::getResultFromCompletableFuture)
                .collect(Collectors.groupingBy(ResponseEntity::getStatusCode));
        assertThat(responsesByHttpStatusCode.get(CREATED),hasSize(10000));
        assertThat(responsesByHttpStatusCode.get(CONFLICT),hasSize(5000));
        //Assert
        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(new BigDecimal("0"))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(new BigDecimal("20000"))));

    }

    private static ResponseEntity<TransactionDTO> getResultFromCompletableFuture(CompletableFuture<ResponseEntity<TransactionDTO>> responseEntityCompletableFuture) {
        try {
            return responseEntityCompletableFuture.get();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}