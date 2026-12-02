package org.fintech.transfer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.fintech.transfer.error.ErrorCode;
import org.fintech.transfer.error.LocalizedException;
import org.fintech.transfer.mapper.PaymentTransferMapper;
import org.fintech.transfer.model.AccountEntity;
import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.model.TransactionEntity;
import org.fintech.transfer.model.TransferDTO;
import org.fintech.transfer.repository.AccountRepository;
import org.fintech.transfer.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.fintech.transfer.error.TransferErrorCodes.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentTransferService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PaymentTransferMapper mapper;

    @Transactional
    public TransactionDTO transferMoney(TransferDTO request) {

        String senderAccountId = request.getSenderAccountId();
        String recipientAccountId = request.getRecipientAccountId();
        BigDecimal amount = request.getAmount();

        if (senderAccountId.equals(recipientAccountId)) {
            throw new LocalizedException(VALIDATION_FAILED, "error.sameAccountTransfer");
        }

        AccountEntity senderAccount;
        AccountEntity recipientAccount;
        if (senderAccountId.compareTo(recipientAccountId) <= 0) {
            senderAccount = findAccountForUpdate(senderAccountId, SENDER_ACCOUNT_NOT_FOUND, "error.senderAccountNotFound");
            recipientAccount = findAccountForUpdate(recipientAccountId, RECIPIENT_ACCOUNT_NOT_FOUND, "error.recipientAccountNotFound");
        } else {
            recipientAccount = findAccountForUpdate(recipientAccountId, RECIPIENT_ACCOUNT_NOT_FOUND, "error.recipientAccountNotFound");
            senderAccount = findAccountForUpdate(senderAccountId, SENDER_ACCOUNT_NOT_FOUND, "error.senderAccountNotFound");
        }

        BigDecimal senderBalance = senderAccount.getBalance();
        BigDecimal recipientBalance = recipientAccount.getBalance();
        log.info("BEFORE TRANSFER: Sender balance : {}, Recipient balance : {}, Amount to be sent : {}", senderBalance, recipientBalance,amount);

        if (senderBalance.compareTo(amount) < 0) {
            throw new LocalizedException(INSUFFICIENT_FUNDS, "error.insufficientFunds");
        }

        senderAccount.setBalance(senderBalance.subtract(amount));
        recipientAccount.setBalance(amount.add(recipientBalance));
        log.info("AFTER TRANSFER: Sender balance : {}, Recipient balance : {}", senderAccount.getBalance(), recipientAccount.getBalance());

        TransactionEntity transaction = mapper.toTransactionEntity(request);
        TransactionEntity saved = transactionRepository.save(transaction);
        return mapper.toTransactionDTO(saved);
    }

    @Transactional
    public TransactionDTO refund(Long transactionId) {
        TransactionEntity original = transactionRepository.findByIdForUpdate(transactionId)
                .orElseThrow(() -> new LocalizedException(TRANSACTION_NOT_FOUND, "error.transactionNotFound"));

        if (transactionRepository.existsByReversalOfTransactionId(transactionId)) {
            throw new LocalizedException(TRANSACTION_ALREADY_REFUNDED, "error.transactionAlreadyRefunded");
        }

        String debitAccountId = original.getRecipientAccountId();
        String creditAccountId = original.getSenderAccountId();

        AccountEntity debitAccount;
        AccountEntity creditAccount;
        if (debitAccountId.compareTo(creditAccountId) <= 0) {
            debitAccount = findAccountForUpdate(debitAccountId, ACCOUNT_NOT_FOUND, "error.accountNotFound");
            creditAccount = findAccountForUpdate(creditAccountId, ACCOUNT_NOT_FOUND, "error.accountNotFound");
        } else {
            creditAccount = findAccountForUpdate(creditAccountId, ACCOUNT_NOT_FOUND, "error.accountNotFound");
            debitAccount = findAccountForUpdate(debitAccountId, ACCOUNT_NOT_FOUND, "error.accountNotFound");
        }

        BigDecimal amount = original.getAmount();
        if (debitAccount.getBalance().compareTo(amount) < 0) {
            throw new LocalizedException(INSUFFICIENT_FUNDS, "error.insufficientFunds");
        }

        debitAccount.setBalance(debitAccount.getBalance().subtract(amount));
        creditAccount.setBalance(creditAccount.getBalance().add(amount));

        TransactionEntity reversal = TransactionEntity.builder()
                .senderAccountId(debitAccountId)
                .recipientAccountId(creditAccountId)
                .amount(amount)
                .reversalOfTransactionId(transactionId)
                .createdOn(OffsetDateTime.now())
                .description("Refund of transaction " + transactionId)
                .build();
        TransactionEntity saved = transactionRepository.save(reversal);
        return mapper.toTransactionDTO(saved);
    }

    private AccountEntity findAccountForUpdate(String accountId, ErrorCode notFoundCode, String messageKey) {
        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new LocalizedException(notFoundCode, messageKey));
    }

}
