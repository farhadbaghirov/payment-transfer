package org.fintech.transfer.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.service.PaymentTransferService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
public class PaymentTransferController {
    private final PaymentTransferService paymentTransferService;

    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionDTO transferMoney(@Valid @RequestBody TransferDTO request) {
        return paymentTransferService.transferMoney(request);
    }

    @PostMapping("/transfers/{id}/refund")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionDTO refund(@PathVariable("id") Long id) {
        return paymentTransferService.refund(id);
    }
}
