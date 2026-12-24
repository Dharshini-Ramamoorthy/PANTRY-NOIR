package com.pantrynoir.pantry.service;

import com.pantrynoir.pantry.dto.*;
import com.pantrynoir.pantry.entity.ExpiryPreset;
import com.pantrynoir.pantry.entity.PantryItem;
import com.pantrynoir.pantry.entity.PantryStatus;
import com.pantrynoir.pantry.entity.UrgencyLevel;
import com.pantrynoir.pantry.exception.BadRequestException;
import com.pantrynoir.pantry.exception.ResourceNotFoundException;
import com.pantrynoir.pantry.repository.PantryItemRepository;
import com.pantrynoir.pantry.util.IngredientNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PantryService {

    private final PantryItemRepository repository;

    public PantryService(PantryItemRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PantryItemResponse addItem(Long userId, PantryItemRequest request) {
        String normalized = IngredientNormalizer.normalize(request.name());
        if (normalized.isEmpty()) {
            throw new BadRequestException("Ingredient name must contain valid characters");
        }
        String displayName = IngredientNormalizer.formatDisplayName(request.name());
        String unit = request.unit().trim().toLowerCase();
        LocalDate expiryDate = resolveExpiryDate(request.expiryPreset(), request.expiryDate());

        // Avoid duplicate active records for the same ingredient + unit + expiry date by merging quantity
        List<PantryItem> existingMatches =
                repository.findByUserIdAndIngredientNameAndStatus(userId, normalized, PantryStatus.ACTIVE);

        for (PantryItem existing : existingMatches) {
            if (existing.getUnit().equalsIgnoreCase(unit) && existing.getExpiryDate().equals(expiryDate)) {
                existing.setQuantity(existing.getQuantity().add(request.quantity()));
                return toResponse(repository.save(existing));
            }
        }

        PantryItem item = new PantryItem();
        item.setUserId(userId);
        item.setIngredientName(normalized);
        item.setDisplayName(displayName);
        item.setQuantity(request.quantity());
        item.setUnit(unit);
        item.setAddedDate(LocalDate.now());
        item.setExpiryDate(expiryDate);
        item.setStatus(PantryStatus.ACTIVE);

        return toResponse(repository.save(item));
    }

    @Transactional(readOnly = true)
    public List<PantryItemResponse> getItems(Long userId, PantryStatus status, UrgencyLevel urgency, String search) {
        List<PantryItem> items = status != null
                ? repository.findByUserIdAndStatusOrderByExpiryDateAscIdAsc(userId, status)
                : repository.findByUserIdOrderByExpiryDateAscIdAsc(userId);

        String searchLower = search == null ? "" : search.trim().toLowerCase();

        return items.stream()
                .map(this::toResponse)
                .filter(item -> urgency == null || item.urgencyLevel() == urgency)
                .filter(item -> searchLower.isEmpty()
                        || item.ingredientName().contains(searchLower)
                        || item.displayName().toLowerCase().contains(searchLower))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PantryItemResponse> getUrgentItems(Long userId, int limit) {
        return repository.findByUserIdAndStatusOrderByExpiryDateAscIdAsc(userId, PantryStatus.ACTIVE)
                .stream()
                .map(this::toResponse)
                .limit(Math.max(1, limit))
                .toList();
    }

    @Transactional(readOnly = true)
    public PantryItemResponse getItemById(Long userId, Long id) {
        PantryItem item = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pantry item not found"));
        return toResponse(item);
    }

    @Transactional
    public PantryItemResponse updateItem(Long userId, Long id, PantryItemUpdateRequest request) {
        PantryItem item = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pantry item not found"));

        if (request.name() != null && !request.name().isBlank()) {
            String normalized = IngredientNormalizer.normalize(request.name());
            if (normalized.isEmpty()) {
                throw new BadRequestException("Ingredient name must contain valid characters");
            }
            item.setIngredientName(normalized);
            item.setDisplayName(IngredientNormalizer.formatDisplayName(request.name()));
        }
        if (request.quantity() != null) {
            item.setQuantity(request.quantity());
        }
        if (request.unit() != null && !request.unit().isBlank()) {
            item.setUnit(request.unit().trim().toLowerCase());
        }
        if (request.expiryDate() != null) {
            item.setExpiryDate(request.expiryDate());
            if (item.getStatus() == PantryStatus.EXPIRED && !request.expiryDate().isBefore(LocalDate.now())) {
                item.setStatus(PantryStatus.ACTIVE);
            }
        }

        return toResponse(repository.save(item));
    }

    @Transactional
    public void deleteItem(Long userId, Long id) {
        PantryItem item = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pantry item not found"));
        repository.delete(item);
    }

    @Transactional(readOnly = true)
    public PantrySummaryResponse getSummary(Long userId) {
        List<PantryItem> active = repository.findByUserIdAndStatusOrderByExpiryDateAscIdAsc(userId, PantryStatus.ACTIVE);
        long critical = 0;
        long warning = 0;
        long fresh = 0;

        for (PantryItem item : active) {
            UrgencyLevel level = classifyUrgency(item.getExpiryDate(), item.getStatus(), LocalDate.now());
            switch (level) {
                case CRITICAL -> critical++;
                case WARNING -> warning++;
                case FRESH -> fresh++;
                default -> {
                }
            }
        }

        long expired = repository.countByUserIdAndStatus(userId, PantryStatus.EXPIRED);
        long used = repository.countByUserIdAndStatus(userId, PantryStatus.USED);

        return new PantrySummaryResponse(active.size(), critical, warning, fresh, expired, used);
    }

    @Transactional
    public DeductionResultResponse deductIngredients(Long userId, DeductIngredientsRequest request) {
        List<DeductionResultResponse.DeductedItemSnapshot> snapshots = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (DeductIngredientsRequest.DeductItem reqItem : request.items()) {
            PantryItem item = repository.findByIdAndUserId(reqItem.pantryItemId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Pantry item not found or does not belong to user: " + reqItem.pantryItemId()));

            if (item.getStatus() != PantryStatus.ACTIVE) {
                throw new BadRequestException(
                        "Cannot deduct from non-active pantry item: " + item.getDisplayName());
            }

            BigDecimal previousQty = item.getQuantity();
            BigDecimal deductQty = reqItem.quantityToDeduct();
            if (deductQty.compareTo(previousQty) > 0) {
                throw new BadRequestException(
                        "Insufficient quantity for " + item.getDisplayName()
                                + " (available: " + previousQty + " " + item.getUnit() + ")");
            }

            PantryStatus previousStatus = item.getStatus();
            UrgencyLevel urgency = classifyUrgency(item.getExpiryDate(), previousStatus, today);
            BigDecimal remaining = previousQty.subtract(deductQty);

            item.setQuantity(remaining);
            if (remaining.compareTo(BigDecimal.ZERO) == 0) {
                item.setStatus(PantryStatus.USED);
            }
            repository.save(item);

            snapshots.add(new DeductionResultResponse.DeductedItemSnapshot(
                    item.getId(),
                    item.getIngredientName(),
                    item.getDisplayName(),
                    item.getUnit(),
                    previousQty,
                    deductQty,
                    remaining,
                    previousStatus,
                    item.getStatus(),
                    urgency
            ));
        }

        return new DeductionResultResponse(snapshots);
    }

    @Transactional
    public void restoreIngredients(Long userId, DeductionResultResponse snapshot) {
        for (DeductionResultResponse.DeductedItemSnapshot entry : snapshot.items()) {
            repository.findByIdAndUserId(entry.pantryItemId(), userId).ifPresent(item -> {
                item.setQuantity(entry.previousQuantity());
                item.setStatus(entry.previousStatus());
                repository.save(item);
            });
        }
    }

    public LocalDate resolveExpiryDate(ExpiryPreset preset, LocalDate customDate) {
        if (customDate != null) {
            return customDate;
        }
        ExpiryPreset effectivePreset = preset != null ? preset : ExpiryPreset.FIVE_DAYS;
        return LocalDate.now().plusDays(effectivePreset.getDaysToAdd());
    }

    public UrgencyLevel classifyUrgency(LocalDate expiryDate, PantryStatus status, LocalDate today) {
        if (status == PantryStatus.EXPIRED || (status == PantryStatus.ACTIVE && expiryDate.isBefore(today))) {
            return UrgencyLevel.EXPIRED;
        }
        long days = ChronoUnit.DAYS.between(today, expiryDate);
        if (days <= 1) {
            return UrgencyLevel.CRITICAL;
        } else if (days <= 3) {
            return UrgencyLevel.WARNING;
        }
        return UrgencyLevel.FRESH;
    }

    private PantryItemResponse toResponse(PantryItem item) {
        LocalDate today = LocalDate.now();
        long daysRemaining = ChronoUnit.DAYS.between(today, item.getExpiryDate());
        UrgencyLevel urgency = classifyUrgency(item.getExpiryDate(), item.getStatus(), today);

        return new PantryItemResponse(
                item.getId(),
                item.getUserId(),
                item.getIngredientName(),
                item.getDisplayName(),
                item.getQuantity(),
                item.getUnit(),
                item.getAddedDate(),
                item.getExpiryDate(),
                daysRemaining,
                urgency,
                item.getStatus(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
