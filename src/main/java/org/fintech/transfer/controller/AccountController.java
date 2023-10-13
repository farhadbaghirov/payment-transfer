package org.fintech.transfer.controller;

import lombok.RequiredArgsConstructor;
import org.fintech.transfer.model.AccountDTO;
import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.service.AccountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping("/accounts")
@RestController
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @GetMapping
    public List<AccountDTO> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/{accountId}")
    public AccountDTO getAccountDetails(@PathVariable("accountId") String accountId) {
        return accountService.getAccountDetails(accountId);
    }

    @GetMapping("/{accountId}/transactions")
    public List<TransactionDTO> getTransactionHistory(@PathVariable("accountId") String accountId) {
        return accountService.getTransactionHistory(accountId);
    }
}
