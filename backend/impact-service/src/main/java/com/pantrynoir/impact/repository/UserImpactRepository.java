package com.pantrynoir.impact.repository;

import com.pantrynoir.impact.entity.UserImpact;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserImpactRepository extends JpaRepository<UserImpact, Long> {
    Optional<UserImpact> findByUserId(Long userId);
}
