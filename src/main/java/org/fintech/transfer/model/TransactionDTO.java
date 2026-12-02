package org.fintech.transfer.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionDTO {
    private Long id;
    private String senderAccountId;
    private String recipientAccountId;
    private BigDecimal amount;
    private OffsetDateTime createdOn;
    private String description;
    private Long reversalOfTransactionId;
    private TransactionType type;
}



