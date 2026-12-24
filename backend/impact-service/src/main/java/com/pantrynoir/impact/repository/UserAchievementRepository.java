package com.pantrynoir.impact.repository;

import com.pantrynoir.impact.entity.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {
    List<UserAchievement> findByUserIdOrderByUnlockedAtDesc(Long userId);
    Optional<UserAchievement> findByUserIdAndAchievementCode(Long userId, String achievementCode);
}
