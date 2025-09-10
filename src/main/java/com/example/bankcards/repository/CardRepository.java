package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CardRepository extends CrudRepository<Card, UUID> {
    Page<Card> findByUserId(UUID userId, Pageable pageable);

    List<Card> findByUserId(UUID userId);

    Optional<Card> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByCardNumber(String cardNumber);

    boolean existsByEncryptedCardNumber(String encryptedCardNumber);

    @Query("SELECT c FROM Card c WHERE c.user.id = :userId AND " +
            "(:status IS NULL OR c.status = :status) AND " +
            "(:cardHolder IS NULL OR LOWER(c.cardHolder) LIKE LOWER(CONCAT('%', :cardHolder, '%')))")
    Page<Card> findByUserIdAndFilters(@Param("userId") UUID userId,
                                      @Param("status") CardStatus status,
                                      @Param("cardHolder") String cardHolder,
                                      Pageable pageable);

    Page<Card> findAll(Pageable pageable);
}