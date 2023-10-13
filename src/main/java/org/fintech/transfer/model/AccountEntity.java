package org.fintech.transfer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "account")
@DynamicUpdate
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountEntity {
    @Id
    private String id;
    @Column(name = "holder_name",nullable = false)
    private String holderName;
    @Column(name = "balance",nullable = false)
    private BigDecimal balance;
}

