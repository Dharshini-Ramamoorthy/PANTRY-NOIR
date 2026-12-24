package com.pantrynoir.pantry.repository;

import com.pantrynoir.pantry.entity.PantryItem;
import com.pantrynoir.pantry.entity.PantryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PantryItemRepository extends JpaRepository<PantryItem, Long> {

    List<PantryItem> findByUserIdAndStatusOrderByExpiryDateAscIdAsc(Long userId, PantryStatus status);

    List<PantryItem> findByUserIdOrderByExpiryDateAscIdAsc(Long userId);

    Optional<PantryItem> findByIdAndUserId(Long id, Long userId);

    List<PantryItem> findByUserIdAndIngredientNameAndStatus(
            Long userId, String ingredientName, PantryStatus status);

    List<PantryItem> findByStatusAndExpiryDateBefore(PantryStatus status, LocalDate date);

    long countByUserIdAndStatus(Long userId, PantryStatus status);
}
