package org.fintech.transfer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fintech.transfer.error.LocalizedException;
import org.fintech.transfer.mapper.PaymentTransferMapper;
import org.fintech.transfer.model.AccountEntity;
import org.fintech.transfer.model.TransactionEntity;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.repository.AccountRepository;
import org.fintech.transfer.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.fintech.transfer.error.TransferErrorCodes.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentTransferService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PaymentTransferMapper mapper;

    @Transactional
    public void transferMoney(TransferDTO request) {

        String senderAccountId = request.getSenderAccountId();
        String recipientAccountId = request.getRecipientAccountId();
        BigDecimal amount = request.getAmount();

        if (senderAccountId.equals(recipientAccountId)) {
            throw new LocalizedException(VALIDATION_FAILED, "error.sameAccountTransfer");
        }

        AccountEntity senderAccount = accountRepository.findByIdForUpdate(senderAccountId)
                .orElseThrow(() -> new LocalizedException(SENDER_ACCOUNT_NOT_FOUND, "error.senderAccountNotFound"));
        AccountEntity recipientAccount = accountRepository.findByIdForUpdate(recipientAccountId)
                .orElseThrow(() -> new LocalizedException(RECIPIENT_ACCOUNT_NOT_FOUND, "error.recipientAccountNotFound"));

        BigDecimal senderBalance = senderAccount.getBalance();
        BigDecimal recipientBalance = recipientAccount.getBalance();
        log.info("BEFORE TRANSFER: Sender balance : {}, Recipient balance : {}, Amount to be sent : {}", senderBalance, recipientBalance,amount);

        if (senderBalance.compareTo(amount) < 0) {
            throw new LocalizedException(INSUFFICIENT_FUNDS, "error.insufficientFunds");
        }

        senderAccount.setBalance(senderBalance.subtract(amount));//depit
        recipientAccount.setBalance(amount.add(recipientBalance));//credit
        log.info("AFTER TRANSFER: Sender balance : {}, Recipient balance : {}", senderAccount.getBalance(), recipientAccount.getBalance());

        TransactionEntity transaction = mapper.toTransactionEntity(request);
        transactionRepository.save(transaction);
    }

}
