package org.fintech.transfer.mapper;

import org.fintech.transfer.model.AccountDTO;
import org.fintech.transfer.model.AccountEntity;
import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.model.TransactionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    List<AccountDTO> toAccountDTOList(List<AccountEntity> accounts);

    AccountDTO toAccountDTO(AccountEntity accountEntity);

    @Mapping(target = "type", ignore = true)
    TransactionDTO toTransactionDTO(TransactionEntity transactionEntity);

    List<TransactionDTO> toTransactionDTOList(List<TransactionEntity> byAccountId);
}
