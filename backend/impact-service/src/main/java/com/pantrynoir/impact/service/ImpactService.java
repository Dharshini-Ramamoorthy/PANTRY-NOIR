package com.pantrynoir.impact.service;

import com.pantrynoir.impact.entity.ImpactEvent;
import com.pantrynoir.impact.entity.UserAchievement;
import com.pantrynoir.impact.entity.UserImpact;
import com.pantrynoir.impact.repository.ImpactEventRepository;
import com.pantrynoir.impact.repository.UserAchievementRepository;
import com.pantrynoir.impact.repository.UserImpactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ImpactService {

    private final UserImpactRepository impactRepository;
    private final UserAchievementRepository achievementRepository;
    private final ImpactEventRepository eventRepository;

    public ImpactService(
            UserImpactRepository impactRepository,
            UserAchievementRepository achievementRepository,
            ImpactEventRepository eventRepository) {
        this.impactRepository = impactRepository;
        this.achievementRepository = achievementRepository;
        this.eventRepository = eventRepository;
    }

    public record ImpactSummaryDto(
            int totalRescuedItems,
            int totalExpiredItems,
            int totalCookingSessions,
            double rescueRate,
            List<AchievementDto> recentAchievements
    ) {}

    public record AchievementDto(
            String code,
            String title,
            String description,
            LocalDateTime unlockedAt
    ) {}

    public record RecordCookingRequest(
            String idempotencyKey,
            String mealId,
            String mealName,
            int itemsRescued
    ) {}

    @Transactional
    public void recordCooking(Long userId, RecordCookingRequest req) {
        if (eventRepository.findByIdempotencyKey(req.idempotencyKey()).isPresent()) {
            return;
        }

        ImpactEvent event = new ImpactEvent();
        event.setUserId(userId);
        event.setIdempotencyKey(req.idempotencyKey());
        event.setEventType("COOKING_RESCUE");
        event.setMealId(req.mealId());
        event.setMealName(req.mealName());
        event.setItemsCount(Math.max(0, req.itemsRescued()));
        event.setCreatedAt(LocalDateTime.now());
        eventRepository.save(event);

        UserImpact impact = impactRepository.findByUserId(userId).orElseGet(() -> {
            UserImpact created = new UserImpact();
            created.setUserId(userId);
            return created;
        });

        impact.setRescuedItems(impact.getRescuedItems() + Math.max(0, req.itemsRescued()));
        impact.setCookingSessions(impact.getCookingSessions() + 1);
        impactRepository.save(impact);

        evaluateAchievements(userId, impact);
    }

    @Transactional(readOnly = true)
    public ImpactSummaryDto getSummary(Long userId) {
        UserImpact impact = impactRepository.findByUserId(userId).orElse(null);
        int rescued = impact != null ? impact.getRescuedItems() : 0;
        int expired = impact != null ? impact.getExpiredItems() : 0;
        int sessions = impact != null ? impact.getCookingSessions() : 0;

        List<AchievementDto> achievements = achievementRepository
                .findByUserIdOrderByUnlockedAtDesc(userId).stream()
                .map(a -> new AchievementDto(a.getAchievementCode(), a.getTitle(), a.getDescription(), a.getUnlockedAt()))
                .toList();

        return new ImpactSummaryDto(rescued, expired, sessions, calculateRescueRate(rescued, expired), achievements);
    }

    @Transactional(readOnly = true)
    public List<AchievementDto> getAchievements(Long userId) {
        return achievementRepository.findByUserIdOrderByUnlockedAtDesc(userId).stream()
                .map(a -> new AchievementDto(a.getAchievementCode(), a.getTitle(), a.getDescription(), a.getUnlockedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ImpactEvent> getHistory(Long userId) {
        return eventRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public double calculateRescueRate(int rescuedItems, int expiredItems) {
        int total = rescuedItems + expiredItems;
        if (total == 0) {
            return 0.0;
        }
        return BigDecimal.valueOf(rescuedItems)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private void evaluateAchievements(Long userId, UserImpact impact) {
        int rescued = impact.getRescuedItems();
        double rate = calculateRescueRate(rescued, impact.getExpiredItems());

        if (rescued >= 1) {
            unlockIfMissing(userId, "FIRST_RESCUE", "First Rescue",
                    "You saved your first ingredient from going to waste.");
        }
        if (rescued >= 10) {
            unlockIfMissing(userId, "WASTE_WARRIOR", "Waste Warrior",
                    "Ten ingredients thoughtfully cooked instead of discarded.");
        }
        if (rescued >= 25) {
            unlockIfMissing(userId, "PANTRY_PRO", "Pantry Pro",
                    "Twenty-five rescued ingredients demonstrate real kitchen mastery.");
        }
        if (rescued >= 50 && rate >= 80.0) {
            unlockIfMissing(userId, "ZERO_WASTE_CHAMPION", "Zero-Waste Champion",
                    "Fifty ingredients rescued while sustaining an 80%+ rescue rate.");
        }
    }

    private void unlockIfMissing(Long userId, String code, String title, String description) {
        if (achievementRepository.findByUserIdAndAchievementCode(userId, code).isEmpty()) {
            UserAchievement ach = new UserAchievement();
            ach.setUserId(userId);
            ach.setAchievementCode(code);
            ach.setTitle(title);
            ach.setDescription(description);
            ach.setUnlockedAt(LocalDateTime.now());
            achievementRepository.save(ach);
        }
    }
}
