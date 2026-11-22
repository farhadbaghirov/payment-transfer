package org.fintech.transfer.repository;

import org.fintech.transfer.model.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity,Long> {

    @Query("select t from TransactionEntity t where (t.senderAccountId =:accountId or t.recipientAccountId =:accountId) order by t.createdOn desc, t.id desc")
    List<TransactionEntity> findByAccountId(String accountId);

}
