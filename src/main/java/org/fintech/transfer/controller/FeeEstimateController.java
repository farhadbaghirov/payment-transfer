package org.fintech.transfer.controller;

import org.fintech.transfer.error.LocalizedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import static org.fintech.transfer.error.TransferErrorCodes.VALIDATION_FAILED;

@RestController
public class FeeEstimateController {

    @GetMapping("/fees/estimate")
    public Map<String, BigDecimal> estimate(@RequestParam("amount") BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new LocalizedException(VALIDATION_FAILED, "error.invalidRequest");
        }
        BigDecimal fee = amount.multiply(new BigDecimal("0.005"))
                .max(new BigDecimal("1.00"))
                .setScale(2, RoundingMode.HALF_UP);
        return Map.of("amount", amount, "fee", fee);
    }
}
