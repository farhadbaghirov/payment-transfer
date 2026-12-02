package org.fintech.transfer.mapper;

import org.fintech.transfer.model.TransactionDTO;
import org.fintech.transfer.model.TransactionEntity;
import org.fintech.transfer.model.TransferDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentTransferMapper {

    @Mapping(target = "createdOn", expression = "java(java.time.OffsetDateTime.now())")
    TransactionEntity toTransactionEntity(TransferDTO request);

    TransactionDTO toTransactionDTO(TransactionEntity transaction);
}
