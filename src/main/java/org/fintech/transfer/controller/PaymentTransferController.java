package org.fintech.transfer.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.service.PaymentTransferService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
public class PaymentTransferController {
    private final PaymentTransferService paymentTransferService;
    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void transferMoney(@Valid @RequestBody TransferDTO request) {
        paymentTransferService.transferMoney(request);
    }
}
