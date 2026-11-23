package org.fintech.transfer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fintech.transfer.error.LocalizedException;
import org.fintech.transfer.mapper.PaymentTransferMapper;
import org.fintech.transfer.model.AccountEntity;
import org.fintech.transfer.model.IdempotencyKeyEntity;
import org.fintech.transfer.model.TransactionEntity;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.repository.AccountRepository;
import org.fintech.transfer.repository.IdempotencyKeyRepository;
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
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final PaymentTransferMapper mapper;

    @Transactional
    public void transferMoney(TransferDTO request, String idempotencyKey) {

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

        if (idempotencyKey != null) {
            IdempotencyKeyEntity existing = idempotencyKeyRepository.findById(idempotencyKey).orElse(null);
            if (existing != null) {
                if (isSamePayload(existing, request)) {
                    return;
                }
                throw new LocalizedException(IDEMPOTENCY_KEY_CONFLICT, "error.idempotencyKeyConflict");
            }
        }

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

        if (idempotencyKey != null) {
            idempotencyKeyRepository.save(IdempotencyKeyEntity.builder()
                    .idempotencyKey(idempotencyKey)
                    .senderAccountId(senderAccountId)
                    .recipientAccountId(recipientAccountId)
                    .amount(amount)
                    .description(request.getDescription())
                    .status("SUCCESS")
                    .build());
        }
    }

    private boolean isSamePayload(IdempotencyKeyEntity existing, TransferDTO request) {
        return existing.getSenderAccountId().equals(request.getSenderAccountId())
                && existing.getRecipientAccountId().equals(request.getRecipientAccountId())
                && existing.getAmount().compareTo(request.getAmount()) == 0
                && existing.getDescription().equals(request.getDescription());
    }

}
