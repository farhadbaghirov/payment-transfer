package org.fintech.transfer.controller;

import org.fintech.transfer.error.ErrorResponse;
import org.fintech.transfer.model.AccountEntity;
import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.repository.AccountRepository;
import org.fintech.transfer.repository.TransactionRepository;
import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.http.HttpStatus.*;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

class PaymentTransferControllerRefundTest extends BaseControllerTest {

    @Autowired
    AccountRepository accountRepository;

    @Autowired
    TransactionRepository transactionRepository;

    @Test
    @DisplayName("Successful refund restores balances and records a linked reversal")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void successfulRefund() {
        //Arrange
        BigDecimal amount = new BigDecimal("100.00");
        TransferDTO transfer = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-2")
                .amount(amount)
                .description("my transfer")
                .build();

        ResponseEntity<TransactionDTO> transferResponse = makePostRequest("/transfer", transfer, new ParameterizedTypeReference<>() {
        });
        assertThat(transferResponse.getStatusCode(), is(equalTo(CREATED)));
        assertThat(transferResponse.getBody(), is(notNullValue()));
        Long transactionId = transferResponse.getBody().getId();
        assertThat(transactionId, is(notNullValue()));

        //Act
        ResponseEntity<TransactionDTO> refundResponse = makePostRequest("/transfers/" + transactionId + "/refund", null, new ParameterizedTypeReference<>() {
        });

        //Assert
        assertThat(refundResponse.getStatusCode(), is(equalTo(CREATED)));

        TransactionDTO reversal = refundResponse.getBody();
        assertThat(reversal, is(notNullValue()));
        assertThat(reversal.getId(), is(notNullValue()));
        assertThat(reversal.getReversalOfTransactionId(), is(equalTo(transactionId)));
        assertThat(reversal.getSenderAccountId(), is(equalTo("account-2")));
        assertThat(reversal.getRecipientAccountId(), is(equalTo("account-1")));
        assertThat(reversal.getAmount(), is(comparesEqualTo(amount)));

        assertThat(getBalance("account-1"), is(comparesEqualTo(new BigDecimal("10000.00"))));
        assertThat(getBalance("account-2"), is(comparesEqualTo(new BigDecimal("10000.00"))));

        assertThat(transactionRepository.findByAccountId("account-1"), hasSize(2));
        assertThat(transactionRepository.findByAccountId("account-2"), hasSize(2));
    }

    @Test
    @DisplayName("Refunding an already refunded transaction is rejected")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void doubleRefundRejected() {
        //Arrange
        TransferDTO transfer = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-2")
                .amount(new BigDecimal("100.00"))
                .description("my transfer")
                .build();

        ResponseEntity<TransactionDTO> transferResponse = makePostRequest("/transfer", transfer, new ParameterizedTypeReference<>() {
        });
        Long transactionId = transferResponse.getBody().getId();

        ResponseEntity<TransactionDTO> firstRefund = makePostRequest("/transfers/" + transactionId + "/refund", null, new ParameterizedTypeReference<>() {
        });
        assertThat(firstRefund.getStatusCode(), is(equalTo(CREATED)));

        //Act
        ResponseEntity<ErrorResponse> secondRefund = makePostRequest("/transfers/" + transactionId + "/refund", null, new ParameterizedTypeReference<>() {
        });

        //Assert
        assertThat(secondRefund.getStatusCode(), is(equalTo(CONFLICT)));
        assertThat(secondRefund.getBody(), is(notNullValue()));
        assertThat(secondRefund.getBody().getCode(), is(equalTo("TRNSFR-0141")));
        assertThat(secondRefund.getBody().getDescription(), is(equalTo("Transaction already refunded")));
    }

    @Test
    @DisplayName("Refunding a non-existent transaction returns 404")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void unknownTransactionId() {
        //Act
        ResponseEntity<ErrorResponse> response = makePostRequest("/transfers/999999/refund", null, new ParameterizedTypeReference<>() {
        });

        //Assert
        assertThat(response.getStatusCode(), is(equalTo(NOT_FOUND)));
        assertThat(response.getBody(), is(notNullValue()));
        assertThat(response.getBody().getCode(), is(equalTo("TRNSFR-0140")));
        assertThat(response.getBody().getDescription(), is(equalTo("Transaction not found")));
    }

    @Test
    @DisplayName("Refund rejected when the original recipient no longer has enough balance")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void insufficientRecipientBalance() {
        //Arrange
        TransferDTO transfer = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-2")
                .amount(new BigDecimal("100.00"))
                .description("my transfer")
                .build();

        ResponseEntity<TransactionDTO> transferResponse = makePostRequest("/transfer", transfer, new ParameterizedTypeReference<>() {
        });
        Long transactionId = transferResponse.getBody().getId();

        AccountEntity recipient = accountRepository.findById("account-2").orElseThrow();
        recipient.setBalance(BigDecimal.ZERO);
        accountRepository.saveAndFlush(recipient);

        //Act
        ResponseEntity<ErrorResponse> refundResponse = makePostRequest("/transfers/" + transactionId + "/refund", null, new ParameterizedTypeReference<>() {
        });

        //Assert
        assertThat(refundResponse.getStatusCode(), is(equalTo(CONFLICT)));
        assertThat(refundResponse.getBody(), is(notNullValue()));
        assertThat(refundResponse.getBody().getCode(), is(equalTo("TRNSFR-0122")));
        assertThat(refundResponse.getBody().getDescription(), is(equalTo("Insufficient funds")));
    }

    private BigDecimal getBalance(String accountId) {
        return accountRepository.findById(accountId).orElseThrow().getBalance();
    }
}
