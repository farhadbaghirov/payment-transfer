package org.fintech.transfer.mapper;

import org.assertj.core.api.Assertions;
import org.fintech.transfer.model.TransactionEntity;
import org.fintech.transfer.model.TransferDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = PaymentTransferMapperTest.MapperTestConfig.class)
class PaymentTransferMapperTest {

    @Autowired
    private PaymentTransferMapper mapper;


    @Test
    void toTransactionD44TOList() {
        //Arrange
        TransferDTO request = TransferDTO.builder()
                .senderAccountId("senderAccountId")
                .recipientAccountId("recipientAccountId")
                .amount(new BigDecimal("12"))
                .description("description")
                .build();

        TransactionEntity expected = TransactionEntity.builder()
                .senderAccountId("senderAccountId")
                .recipientAccountId("recipientAccountId")
                .amount(new BigDecimal("12"))
                .description("description")
                .build();

        OffsetDateTime now = OffsetDateTime.now();
        //Act
        TransactionEntity result = mapper.toTransactionEntity(request);

        //Assert
        Assertions.assertThat(result)
                .usingRecursiveComparison()
                .ignoringFields("createdOn")
                .isEqualTo(expected);

        assertThat(result.getCreatedOn(), is(greaterThan(now)));

    }

    @Configuration
    @ComponentScan("org.fintech.transfer.mapper")
    public static class MapperTestConfig {
    }
}