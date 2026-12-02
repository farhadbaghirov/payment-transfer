package org.fintech.transfer.repository;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.fintech.transfer.model.TransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity,Long> {

    @Query("select t from TransactionEntity t where (t.senderAccountId =:accountId or t.recipientAccountId =:accountId) order by t.createdOn desc, t.id desc")
    List<TransactionEntity> findByAccountId(String accountId);

    @Query("select t from TransactionEntity t where (t.senderAccountId =:accountId or t.recipientAccountId =:accountId) order by t.createdOn desc, t.id desc")
    Page<TransactionEntity> findByAccountId(String accountId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TransactionEntity t where t.id = :transactionId")
    @QueryHints({@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000")})
    Optional<TransactionEntity> findByIdForUpdate(Long transactionId);

    boolean existsByReversalOfTransactionId(Long transactionId);

}
