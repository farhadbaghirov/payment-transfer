package org.fintech.transfer.controller;

import org.fintech.transfer.error.ErrorResponse;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.service.PaymentTransferService;
import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.doThrow;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

class PaymentTransferControllerInternalErrorCaseTest extends BaseControllerTest {


    @MockBean
    private PaymentTransferService paymentTransferService;


    @Test
    @DisplayName("Internal Error In Transfer")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void internalErrorInTransfer() {
        //Arrange
        BigDecimal amount = new BigDecimal("100.00");
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("account-1")
                .recipientAccountId("account-2")
                .amount(amount)
                .description("my transfer")
                .build();
        doThrow(new RuntimeException("not caught runtime exception")).when(paymentTransferService).transferMoney(ArgumentMatchers.any(TransferDTO.class), ArgumentMatchers.nullable(String.class));

        //ACT
        ResponseEntity<ErrorResponse> responseEntity = makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {
        });


        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(INTERNAL_SERVER_ERROR)));
        ErrorResponse body = responseEntity.getBody();
        assertThat(body.getCode(), is(equalTo("TRNSFR-0100")));
        assertThat(body.getDescription(), is(equalTo("Internal Error")));

    }


}