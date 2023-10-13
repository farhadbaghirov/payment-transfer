package org.fintech.transfer.util;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public
class Request {
    private String senderAccountId;
    private String recipientAccountId;
    private BigDecimal amount;
}
