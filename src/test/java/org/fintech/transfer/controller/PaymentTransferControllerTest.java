package org.fintech.transfer.controller;

import org.fintech.transfer.error.ErrorResponse;
import org.fintech.transfer.error.ValidationFailedField;
import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.model.TransactionEntity;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.repository.AccountRepository;
import org.fintech.transfer.repository.TransactionRepository;
import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Example;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.http.HttpStatus.*;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

class PaymentTransferControllerTest extends BaseControllerTest {

    @Autowired
    AccountRepository accountRepository;

    @Autowired
    TransactionRepository transactionRepository;



    @Test
    @DisplayName("Invalid Request( can't deserialize request)")
    void invalidRequest() {
        //Arrange
        String request ="dksjhfsjfdjskfhsdkjfksdfsdf";//not json

        //ACT
        ResponseEntity<ErrorResponse> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(BAD_REQUEST)));

        ErrorResponse responseBody = responseEntity.getBody();
        assertThat(responseBody, is(notNullValue()));
        assertThat(responseBody.getCode(), is(equalTo("TRNSFR-0101")));
        assertThat(responseBody.getDescription(), is(equalTo("Invalid Request")));
    }

    @Test
    @DisplayName("Validation Test('senderAccountId','recipientAccountId','description' fields must have validation errors in API response)")
    void validationTestSenderAccountIdAndRecipientAccountIdAndDescriptionFields() {
        //Arrange
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("")
                .recipientAccountId(null)
                .amount(new BigDecimal("100.21"))
                .description(" ")
                .build();

        //ACT
        ResponseEntity<ErrorResponse> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(BAD_REQUEST)));

        ErrorResponse responseBody = responseEntity.getBody();
        assertThat(responseBody, is(notNullValue()));
        assertThat(responseBody.getCode(), is(equalTo("TRNSFR-0101")));
        assertThat(responseBody.getDescription(), is(equalTo("Validation Failed")));
        assertThat(responseBody.getFields(), hasSize(3));
        assertThat(responseBody.getFields(), containsInAnyOrder(
                new ValidationFailedField("recipientAccountId", "Recipient account must be set in request"),
                new ValidationFailedField("senderAccountId", "Sender account must be set in request"),
                new ValidationFailedField("description", "Transfer description must be set in request")
        ));
    }


    @DisplayName("Validation Test('amount' field must have validation error in API response in the following cases)")
    @ParameterizedTest(name = "#{index} -  testing 'amount' field  in the  ''{2}'' case ")
    @MethodSource("invalidAmounts")
    void validationTestAmountField(BigDecimal amountToBeTested, ValidationFailedField expectedValidationFail, String testDescription) {
        //Arrange
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("account1")
                .recipientAccountId("account2")
                .amount(amountToBeTested)
                .description("my payment desc")
                .build();

        //ACT
        ResponseEntity<ErrorResponse> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(BAD_REQUEST)));

        ErrorResponse responseBody = responseEntity.getBody();
        assertThat(responseBody, is(notNullValue()));
        assertThat(responseBody.getCode(), is(equalTo("TRNSFR-0101")));
        assertThat(responseBody.getDescription(), is(equalTo("Validation Failed")));
        assertThat(responseBody.getFields(), hasSize(1));
        assertThat(responseBody.getFields(), contains(expectedValidationFail));
    }


    @Test
    @DisplayName("Invalid Sender Account")
    void invalidSenderAccount() {
        //Arrange
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("nonExistAccount")
                .recipientAccountId("account-1")
                .amount(new BigDecimal("1"))
                .description("my transfer")
                .build();

        //ACT
        ResponseEntity<ErrorResponse> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(NOT_FOUND)));

        ErrorResponse responseBody = responseEntity.getBody();
        assertThat(responseBody, is(notNullValue()));
        assertThat(responseBody.getCode(), is(equalTo("TRNSFR-0120")));
        assertThat(responseBody.getDescription(), is(equalTo("Sender account not found")));
    }


    @Test
    @DisplayName("Invalid Recipient Account")
    void invalidRecipientAccount() {
        //Arrange
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("nonExistAccount")
                .amount(new BigDecimal("1"))
                .description("my transfer")
                .build();

        //ACT
        ResponseEntity<ErrorResponse> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(NOT_FOUND)));

        ErrorResponse responseBody = responseEntity.getBody();
        assertThat(responseBody, is(notNullValue()));
        assertThat(responseBody.getCode(), is(equalTo("TRNSFR-0121")));
        assertThat(responseBody.getDescription(), is(equalTo("Recipient account not found")));
    }


    @Test
    @DisplayName("Insufficient Funds")
    void insufficientFunds() {
        //Arrange
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-2")
                .amount(new BigDecimal("100000"))
                .description("my transfer")
                .build();

        //ACT
        ResponseEntity<ErrorResponse> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(CONFLICT)));

        ErrorResponse responseBody = responseEntity.getBody();
        assertThat(responseBody, is(notNullValue()));
        assertThat(responseBody.getCode(), is(equalTo("TRNSFR-0122")));
        assertThat(responseBody.getDescription(), is(equalTo("Insufficient funds")));
    }


    @Test
    @DisplayName("Success Transfer")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void successTransfer() {
        //Arrange
        BigDecimal amount = new BigDecimal("100.00");
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-2")
                .amount(amount)
                .description("my transfer")
                .build();

        //ACT
        ResponseEntity<TransactionDTO> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(CREATED)));
        assertThat(responseEntity.getBody(), is(notNullValue()));
        assertThat(responseEntity.getBody().getId(), is(notNullValue()));
        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(new BigDecimal("9900.00"))));
        assertThat(getBalanceForAccount("account-2"), is(comparesEqualTo(new BigDecimal("10100.00"))));
        List<TransactionEntity> transactions = transactionRepository.findAll(Example.of(TransactionEntity.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-2")
                .amount(amount)
                .description("my transfer")
                .build()));

        assertThat(transactions, hasSize(1));
    }


    @Test
    @DisplayName("Same Account Transfer")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void sameAccountTransfer() {
        //Arrange
        BigDecimal amount = new BigDecimal("30.00");
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-1")
                .amount(amount)
                .description("my transfer")
                .build();

        //ACT
        ResponseEntity<ErrorResponse> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(BAD_REQUEST)));

        ErrorResponse responseBody = responseEntity.getBody();
        assertThat(responseBody, is(notNullValue()));
        assertThat(responseBody.getCode(), is(equalTo("TRNSFR-0101")));
        assertThat(responseBody.getDescription(), is(equalTo("Sender and recipient accounts must be different")));
        assertThat(getBalanceForAccount("account-1"), is(comparesEqualTo(new BigDecimal("10000.00"))));
        List<TransactionEntity> transactions = transactionRepository.findAll(Example.of(TransactionEntity.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-1")
                .build()));

        assertThat(transactions, is(empty()));
    }


    @Test
    @DisplayName("Same Account Transfer with Insufficient Funds")
    void sameAccountTransferWithInsufficientFunds() {
        //Arrange
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-1")
                .amount(new BigDecimal("100000"))
                .description("my transfer")
                .build();

        //ACT
        ResponseEntity<ErrorResponse> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(BAD_REQUEST)));

        ErrorResponse responseBody = responseEntity.getBody();
        assertThat(responseBody, is(notNullValue()));
        assertThat(responseBody.getCode(), is(equalTo("TRNSFR-0101")));
        assertThat(responseBody.getDescription(), is(equalTo("Sender and recipient accounts must be different")));
    }


    @Test
    @DisplayName("Same Non-Existing Account Transfer")
    void sameNonExistingAccountTransfer() {
        //Arrange
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("nonExistAccount")
                .recipientAccountId("nonExistAccount")
                .amount(new BigDecimal("1"))
                .description("my transfer")
                .build();

        //ACT
        ResponseEntity<ErrorResponse> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(BAD_REQUEST)));

        ErrorResponse responseBody = responseEntity.getBody();
        assertThat(responseBody, is(notNullValue()));
        assertThat(responseBody.getCode(), is(equalTo("TRNSFR-0101")));
        assertThat(responseBody.getDescription(), is(equalTo("Sender and recipient accounts must be different")));
    }

    private BigDecimal getBalanceForAccount(String accountId) {
        return accountRepository.findById(accountId).orElseThrow().getBalance();
    }


    private static Stream<Arguments> invalidAmounts() {

        return Stream.of(
                Arguments.of(new BigDecimal("-100.21"), new ValidationFailedField("amount", "Transfer amount must be positive decimal."), "negative amount"),
                Arguments.of(new BigDecimal("1000001"), new ValidationFailedField("amount", "Transfer amount must be less than 1000000"), "bigger than max amount"),
                Arguments.of(new BigDecimal("12.1233"), new ValidationFailedField("amount", "Transfer amount fraction part must be precision of 2."), "fraction part is not precision of 2")
        );
    }

}