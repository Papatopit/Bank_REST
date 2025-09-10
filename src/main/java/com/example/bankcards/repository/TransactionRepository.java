package com.example.bankcards.repository;

import com.example.bankcards.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    @Query("SELECT t FROM Transaction t WHERE " +
            "t.fromCard.user.id = :userId OR t.toCard.user.id = :userId")
    Page<Transaction> findByUserId(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE " +
            "(t.fromCard.id = :cardId OR t.toCard.id = :cardId) AND " +
            "(t.fromCard.user.id = :userId OR t.toCard.user.id = :userId)")
    Page<Transaction> findByCardIdAndUserId(@Param("cardId") UUID cardId,
                                            @Param("userId") UUID userId,
                                            Pageable pageable);
}