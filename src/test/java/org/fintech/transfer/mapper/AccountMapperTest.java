package org.fintech.transfer.mapper;

import org.fintech.transfer.model.AccountDTO;
import org.fintech.transfer.model.AccountEntity;
import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.model.TransactionEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = AccountMapperTest.MapperTestConfig.class)
class AccountMapperTest {
    public static final OffsetDateTime NOW = OffsetDateTime.now();
    public static final BigDecimal BALANCE = new BigDecimal("12");
    @Autowired
    private AccountMapper accountMapper;

    @Test
    void toTransactionDTOList() {
        //Arrange
        List<TransactionEntity> transactionEntities = List.of(
                TransactionEntity.builder()
                        .id(1L)
                        .senderAccountId("senderAccountId")
                        .recipientAccountId("recipientAccountId")
                        .amount(BALANCE)
                        .createdOn(NOW)
                        .description("description")
                        .build()
        );
        List<TransactionDTO> expected = List.of(
                TransactionDTO.builder()
                        .id(1L)
                        .senderAccountId("senderAccountId")
                        .recipientAccountId("recipientAccountId")
                        .amount(BALANCE)
                        .createdOn(NOW)
                        .description("description")
                        .build()

        );

        //Act
        List<TransactionDTO> transactionDTOList = accountMapper.toTransactionDTOList(transactionEntities);

        //Assert
        assertThat(transactionDTOList, is(equalTo(expected)));
    }


    @Test
    void toTransactionD44TOList() {
        //Arrange
        List<AccountEntity> byAccountId = List.of(
                AccountEntity.builder()
                        .id("id")
                        .holderName("holderName")
                        .balance(BALANCE)
                        .build()
        );
        List<AccountDTO> expected = List.of(
                AccountDTO.builder()
                        .id("id")
                        .holderName("holderName")
                        .balance(BALANCE)
                        .build()

        );

        //Act
        List<AccountDTO> transactionDTOList = accountMapper.toAccountDTOList(byAccountId);

        //Assert
        assertThat(transactionDTOList, is(equalTo(expected)));

    }

    @Configuration
    @ComponentScan("org.fintech.transfer.mapper")
    public static class MapperTestConfig {
    }
}