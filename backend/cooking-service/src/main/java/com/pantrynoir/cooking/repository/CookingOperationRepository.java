package com.pantrynoir.cooking.repository;

import com.pantrynoir.cooking.entity.CookingOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CookingOperationRepository extends JpaRepository<CookingOperation, Long> {
    Optional<CookingOperation> findByIdempotencyKey(String idempotencyKey);
}
