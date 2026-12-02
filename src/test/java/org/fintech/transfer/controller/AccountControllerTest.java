package org.fintech.transfer.controller;

import org.assertj.core.api.Assertions;
import org.fintech.transfer.error.ErrorResponse;
import org.fintech.transfer.model.AccountDTO;
import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.model.TransactionType;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

class AccountControllerTest extends BaseControllerTest {

    @Test
    @DisplayName("List of Accounts is returned in '/accounts' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void listOfAccounts() {
        //Arrange

        //Act
        ResponseEntity<PagedAccounts> responseEntity = makeGetRequest("/accounts", new ParameterizedTypeReference<PagedAccounts>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        PagedAccounts page = responseEntity.getBody();
        assertThat(page, is(notNullValue()));
        assertThat(page.getTotalElements(), is(10L));
        assertThat(page.getTotalPages(), is(1));
        assertThat(page.getNumber(), is(0));
        assertThat(page.getSize(), is(20));
        assertThat(page.getContent(), contains(
                new AccountDTO("account-1", "Account 1", new BigDecimal("10000.00")),
                new AccountDTO("account-10", "Account 10", new BigDecimal("10000.00")),
                new AccountDTO("account-2", "Account 2", new BigDecimal("10000.00")),
                new AccountDTO("account-3", "Account 3", new BigDecimal("10000.00")),
                new AccountDTO("account-4", "Account 4", new BigDecimal("10000.00")),
                new AccountDTO("account-5", "Account 5", new BigDecimal("10000.00")),
                new AccountDTO("account-6", "Account 6", new BigDecimal("10000.00")),
                new AccountDTO("account-7", "Account 7", new BigDecimal("10000.00")),
                new AccountDTO("account-8", "Account 8", new BigDecimal("10000.00")),
                new AccountDTO("account-9", "Account 9", new BigDecimal("10000.00"))
        ));
    }

    @Test
    @DisplayName("Accounts are paginated by page and size in '/accounts' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void accountsPaginatedByPageAndSize() {
        //Arrange

        //Act
        ResponseEntity<PagedAccounts> firstPage = makeGetRequest("/accounts?page=0&size=3", new ParameterizedTypeReference<PagedAccounts>() {
        });
        ResponseEntity<PagedAccounts> secondPage = makeGetRequest("/accounts?page=1&size=3", new ParameterizedTypeReference<PagedAccounts>() {
        });

        //Assert
        assertThat(firstPage.getStatusCode(), is(equalTo(OK)));
        assertThat(firstPage.getBody().getTotalElements(), is(10L));
        assertThat(firstPage.getBody().getTotalPages(), is(4));
        assertThat(firstPage.getBody().getContent(), contains(
                new AccountDTO("account-1", "Account 1", new BigDecimal("10000.00")),
                new AccountDTO("account-10", "Account 10", new BigDecimal("10000.00")),
                new AccountDTO("account-2", "Account 2", new BigDecimal("10000.00"))
        ));

        assertThat(secondPage.getStatusCode(), is(equalTo(OK)));
        assertThat(secondPage.getBody().getContent(), contains(
                new AccountDTO("account-3", "Account 3", new BigDecimal("10000.00")),
                new AccountDTO("account-4", "Account 4", new BigDecimal("10000.00")),
                new AccountDTO("account-5", "Account 5", new BigDecimal("10000.00"))
        ));
    }

    @Test
    @DisplayName("Out-of-range page returns empty content in '/accounts' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void outOfRangePageReturnsEmptyContent() {
        //Arrange

        //Act
        ResponseEntity<PagedAccounts> responseEntity = makeGetRequest("/accounts?page=99&size=3", new ParameterizedTypeReference<PagedAccounts>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        assertThat(responseEntity.getBody().getContent(), is(empty()));
        assertThat(responseEntity.getBody().getTotalElements(), is(10L));
    }

    @Test
    @DisplayName("Invalid pagination params return 400 in '/accounts' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void invalidPaginationParamsReturnBadRequest() {
        //Arrange

        //Act & Assert
        assertThat(makeGetRequest("/accounts?size=0", new ParameterizedTypeReference<ErrorResponse>() {
        }).getStatusCode(), is(equalTo(BAD_REQUEST)));
        assertThat(makeGetRequest("/accounts?page=-1", new ParameterizedTypeReference<ErrorResponse>() {
        }).getStatusCode(), is(equalTo(BAD_REQUEST)));
        assertThat(makeGetRequest("/accounts?size=101", new ParameterizedTypeReference<ErrorResponse>() {
        }).getStatusCode(), is(equalTo(BAD_REQUEST)));
        assertThat(makeGetRequest("/accounts?page=abc", new ParameterizedTypeReference<ErrorResponse>() {
        }).getStatusCode(), is(equalTo(BAD_REQUEST)));
    }


    @Test
    @DisplayName("Account Not Found in '/accounts/${accountId}' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void accountNotFoundInFindAccountByAccountId() {
        //Arrange

        String nonExistentAccount = "nonExistentAccount";
        //Act
        ResponseEntity<ErrorResponse> responseEntity = makeGetRequest("/accounts/"+nonExistentAccount, new ParameterizedTypeReference<>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(NOT_FOUND)));

        ErrorResponse errorResponse = responseEntity.getBody();
        assertThat(errorResponse.getCode(),is(equalTo("TRNSFR-0130")));
        assertThat(errorResponse.getDescription(),is(equalTo("Account not Found")));
    }

    @Test
    @DisplayName("Account Found in '/accounts/${accountId}' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void accountFoundInFindAccountByAccountId() {
        //Arrange

        String account = "account-1";
        //Act
        ResponseEntity<AccountDTO> responseEntity = makeGetRequest("/accounts/"+account, new ParameterizedTypeReference<AccountDTO>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));


        assertThat(responseEntity.getBody(),is(equalTo(new AccountDTO("account-1", "Account 1", new BigDecimal("10000.00")))));
    }



    @Test
    @DisplayName("Account Not Found in '/accounts/${accountId}/transactions' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void accountFoundInFindTransactionsByAccountId() {
        //Arrange
        String nonExistentAccount = "nonExistentAccount";

        //Act
        ResponseEntity<ErrorResponse> responseEntity = makeGetRequest("/accounts/"+nonExistentAccount+"/transactions", new ParameterizedTypeReference<ErrorResponse>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(NOT_FOUND)));

        ErrorResponse errorResponse = responseEntity.getBody();
        assertThat(errorResponse.getCode(),is(equalTo("TRNSFR-0130")));
        assertThat(errorResponse.getDescription(),is(equalTo("Account not Found")));
    }


    @Test
    @DisplayName("Transactions Found in '/accounts/${accountId}/transactions' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void transactionsFoundInFindTransactionsByAccountId() {
        //Arrange
        String senderAccountId = "account-1";
        String recipientAccountId = "account-2";
        transferMoney("account-1","account-2",new BigDecimal("1.51"),"desc1");
        transferMoney("account-1","account-2",new BigDecimal("2.51"),"desc2");
        transferMoney("account-1","account-2",new BigDecimal("3.51"),"desc3");

        //Act
        ResponseEntity<PagedTransactions> senderTransactions = makeGetRequest("/accounts/"+senderAccountId+"/transactions", new ParameterizedTypeReference<PagedTransactions>() {});
        ResponseEntity<PagedTransactions> recipientTransactions = makeGetRequest("/accounts/"+recipientAccountId+"/transactions", new ParameterizedTypeReference<PagedTransactions>() {});

        //Assert
        assertThat(senderTransactions.getStatusCode(), is(equalTo(OK)));
        assertThat(senderTransactions.getBody().getTotalElements(), is(3L));
        assertThat(senderTransactions.getBody().getTotalPages(), is(1));

        //we ignore "id", "createdOn" fields becuase it can't be predicted, one of them is db incremental, other is OffsetDateTime.now()
        Assertions.assertThat(senderTransactions.getBody().getContent())
                .usingRecursiveComparison()
                .ignoringFields("id", "createdOn")
                .isEqualTo( List.of(
                                TransactionDTO.builder()
                                        .senderAccountId("account-1")
                                        .recipientAccountId("account-2")
                                        .amount(new BigDecimal("3.51"))
                                        .description("desc3")
                                        .type(TransactionType.OUTGOING)
                                        .build(),
                        TransactionDTO.builder()
                                .senderAccountId("account-1")
                                .recipientAccountId("account-2")
                                .amount(new BigDecimal("2.51"))
                                .description("desc2")
                                .type(TransactionType.OUTGOING)
                                .build(),
                        TransactionDTO.builder()
                                .senderAccountId("account-1")
                                .recipientAccountId("account-2")
                                .amount(new BigDecimal("1.51"))
                                .description("desc1")
                                .type(TransactionType.OUTGOING)
                                .build()

                        )
                );


        Assertions.assertThat(recipientTransactions.getBody().getContent())
                .usingRecursiveComparison()
                .ignoringFields("id", "createdOn")
                .isEqualTo( List.of(
                                TransactionDTO.builder()
                                        .senderAccountId("account-1")
                                        .recipientAccountId("account-2")
                                        .amount(new BigDecimal("3.51"))
                                        .description("desc3")
                                        .type(TransactionType.INCOMING)
                                        .build(),
                                TransactionDTO.builder()
                                        .senderAccountId("account-1")
                                        .recipientAccountId("account-2")
                                        .amount(new BigDecimal("2.51"))
                                        .description("desc2")
                                        .type(TransactionType.INCOMING)
                                        .build(),
                                TransactionDTO.builder()
                                        .senderAccountId("account-1")
                                        .recipientAccountId("account-2")
                                        .amount(new BigDecimal("1.51"))
                                        .description("desc1")
                                        .type(TransactionType.INCOMING)
                                        .build()

                        )
                );

    }

    @Test
    @DisplayName("Transactions with same createdOn are ordered by id desc in '/accounts/${accountId}/transactions' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql", "/transactions-same-created-on-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void transactionsWithSameCreatedOnOrderedByIdDescInFindTransactionsByAccountId() {
        //Arrange
        String accountId = "account-1";

        //Act
        ResponseEntity<PagedTransactions> transactions = makeGetRequest("/accounts/"+accountId+"/transactions", new ParameterizedTypeReference<>() {});

        //Assert
        assertThat(transactions.getStatusCode(), is(equalTo(OK)));

        Assertions.assertThat(transactions.getBody().getContent())
                .extracting(TransactionDTO::getId)
                .containsExactly(9L, 5L);
    }

    @Test
    @DisplayName("Transactions are paginated by page and size in '/accounts/${accountId}/transactions' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void transactionsPaginatedByPageAndSize() {
        //Arrange
        String accountId = "account-1";
        transferMoney("account-1","account-2",new BigDecimal("1.51"),"desc1");
        transferMoney("account-1","account-2",new BigDecimal("2.51"),"desc2");
        transferMoney("account-1","account-2",new BigDecimal("3.51"),"desc3");

        //Act
        ResponseEntity<PagedTransactions> firstPage = makeGetRequest("/accounts/"+accountId+"/transactions?page=0&size=2", new ParameterizedTypeReference<PagedTransactions>() {});
        ResponseEntity<PagedTransactions> secondPage = makeGetRequest("/accounts/"+accountId+"/transactions?page=1&size=2", new ParameterizedTypeReference<PagedTransactions>() {});

        //Assert
        assertThat(firstPage.getStatusCode(), is(equalTo(OK)));
        assertThat(firstPage.getBody().getTotalElements(), is(3L));
        assertThat(firstPage.getBody().getTotalPages(), is(2));
        assertThat(firstPage.getBody().getNumber(), is(0));
        assertThat(firstPage.getBody().getSize(), is(2));
        assertThat(firstPage.getBody().getContent(), hasSize(2));

        Assertions.assertThat(firstPage.getBody().getContent())
                .usingRecursiveComparison()
                .ignoringFields("id", "createdOn")
                .isEqualTo(List.of(
                        TransactionDTO.builder()
                                .senderAccountId("account-1")
                                .recipientAccountId("account-2")
                                .amount(new BigDecimal("3.51"))
                                .description("desc3")
                                .type(TransactionType.OUTGOING)
                                .build(),
                        TransactionDTO.builder()
                                .senderAccountId("account-1")
                                .recipientAccountId("account-2")
                                .amount(new BigDecimal("2.51"))
                                .description("desc2")
                                .type(TransactionType.OUTGOING)
                                .build()
                ));

        assertThat(secondPage.getStatusCode(), is(equalTo(OK)));
        assertThat(secondPage.getBody().getContent(), hasSize(1));

        Assertions.assertThat(secondPage.getBody().getContent())
                .usingRecursiveComparison()
                .ignoringFields("id", "createdOn")
                .isEqualTo(List.of(
                        TransactionDTO.builder()
                                .senderAccountId("account-1")
                                .recipientAccountId("account-2")
                                .amount(new BigDecimal("1.51"))
                                .description("desc1")
                                .type(TransactionType.OUTGOING)
                                .build()
                ));
    }

    @Test
    @DisplayName("Out-of-range page returns empty content in '/accounts/${accountId}/transactions' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void outOfRangePageReturnsEmptyContentForTransactions() {
        //Arrange
        String accountId = "account-1";
        transferMoney("account-1","account-2",new BigDecimal("1.51"),"desc1");

        //Act
        ResponseEntity<PagedTransactions> responseEntity = makeGetRequest("/accounts/"+accountId+"/transactions?page=99&size=3", new ParameterizedTypeReference<PagedTransactions>() {});

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        assertThat(responseEntity.getBody().getContent(), is(empty()));
        assertThat(responseEntity.getBody().getTotalElements(), is(1L));
    }

    @Test
    @DisplayName("Invalid pagination params return 400 in '/accounts/${accountId}/transactions' API")
    @Sql(scripts = {"/transfers-delete.sql", "/accounts-insert.sql"}, executionPhase = BEFORE_TEST_METHOD)
    void invalidPaginationParamsReturnBadRequestForTransactions() {
        //Arrange
        String accountId = "account-1";

        //Act & Assert
        assertThat(makeGetRequest("/accounts/"+accountId+"/transactions?size=0", new ParameterizedTypeReference<ErrorResponse>() {
        }).getStatusCode(), is(equalTo(BAD_REQUEST)));
        assertThat(makeGetRequest("/accounts/"+accountId+"/transactions?page=-1", new ParameterizedTypeReference<ErrorResponse>() {
        }).getStatusCode(), is(equalTo(BAD_REQUEST)));
        assertThat(makeGetRequest("/accounts/"+accountId+"/transactions?size=101", new ParameterizedTypeReference<ErrorResponse>() {
        }).getStatusCode(), is(equalTo(BAD_REQUEST)));
        assertThat(makeGetRequest("/accounts/"+accountId+"/transactions?page=abc", new ParameterizedTypeReference<ErrorResponse>() {
        }).getStatusCode(), is(equalTo(BAD_REQUEST)));
    }

    private ResponseEntity<Void> transferMoney(String senderAccountId, String recipientAccountId, BigDecimal amount, String description) {
        TransferDTO request = TransferDTO.builder()
                .senderAccountId(senderAccountId)
                .recipientAccountId(recipientAccountId)
                .amount(amount)
                .description(description)
                .build();
        return makePostRequest("/transfer", request, new ParameterizedTypeReference<>() {});
    }

    public static class PagedAccounts {
        private List<AccountDTO> content;
        private long totalElements;
        private int totalPages;
        private int number;
        private int size;

        public List<AccountDTO> getContent() {
            return content;
        }

        public void setContent(List<AccountDTO> content) {
            this.content = content;
        }

        public long getTotalElements() {
            return totalElements;
        }

        public void setTotalElements(long totalElements) {
            this.totalElements = totalElements;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public int getNumber() {
            return number;
        }

        public void setNumber(int number) {
            this.number = number;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }
    }


    public static class PagedTransactions {
        private List<TransactionDTO> content;
        private long totalElements;
        private int totalPages;
        private int number;
        private int size;

        public List<TransactionDTO> getContent() {
            return content;
        }

        public void setContent(List<TransactionDTO> content) {
            this.content = content;
        }

        public long getTotalElements() {
            return totalElements;
        }

        public void setTotalElements(long totalElements) {
            this.totalElements = totalElements;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public int getNumber() {
            return number;
        }

        public void setNumber(int number) {
            this.number = number;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }
    }


}