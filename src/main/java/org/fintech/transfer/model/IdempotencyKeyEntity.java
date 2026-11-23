package org.fintech.transfer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "idempotency_key")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IdempotencyKeyEntity {
    @Id
    @Column(name = "idempotency_key")
    private String idempotencyKey;
    @Column(name = "sender_account_id", nullable = false)
    private String senderAccountId;
    @Column(name = "recipient_account_id", nullable = false)
    private String recipientAccountId;
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    private String description;
    @Column(name = "status", nullable = false)
    private String status;
}
