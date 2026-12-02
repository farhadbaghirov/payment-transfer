package org.fintech.transfer.service;

import lombok.RequiredArgsConstructor;
import org.fintech.transfer.error.LocalizedException;
import org.fintech.transfer.mapper.AccountMapper;
import org.fintech.transfer.model.AccountDTO;
import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.model.TransactionType;
import org.fintech.transfer.repository.AccountRepository;
import org.fintech.transfer.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static org.fintech.transfer.error.TransferErrorCodes.ACCOUNT_NOT_FOUND;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountMapper accountMapper;


    public Page<AccountDTO> getAllAccounts(Pageable pageable) {
        return accountRepository.findAllByOrderByIdAsc(pageable).map(accountMapper::toAccountDTO);
    }

    public AccountDTO getAccountDetails(String accountId) {
        return Optional.of(accountId)
                .flatMap(accountRepository::findById)
                .map(accountMapper::toAccountDTO)
                .orElseThrow(() -> new LocalizedException(ACCOUNT_NOT_FOUND, "error.accountNotFound"));
    }

    public Page<TransactionDTO> getTransactionHistory(String accountId, Pageable pageable) {
        if (!accountRepository.existsById(accountId)) {
            throw new LocalizedException(ACCOUNT_NOT_FOUND, "error.accountNotFound");
        }
        return transactionRepository.findByAccountId(accountId, pageable)
                .map(transaction -> {
                    TransactionDTO dto = accountMapper.toTransactionDTO(transaction);
                    dto.setType(accountId.equals(transaction.getSenderAccountId())
                            ? TransactionType.OUTGOING
                            : TransactionType.INCOMING);
                    return dto;
                });
    }
}
