package com.pantrynoir.impact.repository;

import com.pantrynoir.impact.entity.ImpactEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ImpactEventRepository extends JpaRepository<ImpactEvent, Long> {
    Optional<ImpactEvent> findByIdempotencyKey(String idempotencyKey);
    List<ImpactEvent> findByUserIdOrderByCreatedAtDesc(Long userId);
}
