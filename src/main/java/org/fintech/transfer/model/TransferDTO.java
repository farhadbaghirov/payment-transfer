package org.fintech.transfer.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransferDTO {
    @NotBlank(message = "{validation.transfer.senderAccountId.NotBlank}")
    private String senderAccountId;
    @NotBlank(message = "{validation.transfer.recipientAccountId.notBlank}")
    private String recipientAccountId;
    @Positive(message = "{validation.transfer.amount.Positive}")
    @DecimalMax(value = "1000000",message = "{validation.transfer.amount.DecimalMax}")
    @Digits(integer = 7,fraction = 2,message = "{validation.transfer.amount.Digits}")
    private BigDecimal amount;
    @NotBlank(message = "{validation.transfer.description.notBlank}")
    private String description;
}
