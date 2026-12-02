package org.fintech.transfer.controller;

import lombok.RequiredArgsConstructor;
import org.fintech.transfer.error.LocalizedException;
import org.fintech.transfer.model.AccountDTO;
import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.service.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.fintech.transfer.error.TransferErrorCodes.VALIDATION_FAILED;

@RequestMapping("/accounts")
@RestController
@RequiredArgsConstructor
public class AccountController {
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final AccountService accountService;

    @GetMapping
    public Page<AccountDTO> getAllAccounts(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "" + DEFAULT_PAGE_SIZE) int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new LocalizedException(VALIDATION_FAILED, "error.invalidRequest");
        }
        return accountService.getAllAccounts(PageRequest.of(page, size));
    }

    @GetMapping("/{accountId}")
    public AccountDTO getAccountDetails(@PathVariable("accountId") String accountId) {
        return accountService.getAccountDetails(accountId);
    }

    @GetMapping("/{accountId}/transactions")
    public Page<TransactionDTO> getTransactionHistory(
            @PathVariable("accountId") String accountId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "" + DEFAULT_PAGE_SIZE) int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new LocalizedException(VALIDATION_FAILED, "error.invalidRequest");
        }
        return accountService.getTransactionHistory(accountId, PageRequest.of(page, size));
    }
}
