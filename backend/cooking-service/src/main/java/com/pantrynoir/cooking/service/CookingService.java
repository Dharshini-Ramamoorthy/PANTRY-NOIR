package com.pantrynoir.cooking.service;

import com.pantrynoir.cooking.client.ImpactClient;
import com.pantrynoir.cooking.client.PantryClient;
import com.pantrynoir.cooking.dto.ConfirmCookingRequest;
import com.pantrynoir.cooking.dto.CookingHistoryResponse;
import com.pantrynoir.cooking.entity.CookingHistory;
import com.pantrynoir.cooking.entity.CookingOperation;
import com.pantrynoir.cooking.entity.OperationStatus;
import com.pantrynoir.cooking.entity.RescuedIngredient;
import com.pantrynoir.cooking.repository.CookingHistoryRepository;
import com.pantrynoir.cooking.repository.CookingOperationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CookingService {

    private static final Logger log = LoggerFactory.getLogger(CookingService.class);

    private final CookingOperationRepository operationRepository;
    private final CookingHistoryRepository historyRepository;
    private final PantryClient pantryClient;
    private final ImpactClient impactClient;

    public CookingService(
            CookingOperationRepository operationRepository,
            CookingHistoryRepository historyRepository,
            PantryClient pantryClient,
            ImpactClient impactClient) {
        this.operationRepository = operationRepository;
        this.historyRepository = historyRepository;
        this.pantryClient = pantryClient;
        this.impactClient = impactClient;
    }

    /**
     * Saga orchestrator for cooking confirmation with idempotency protection
     * and compensating rollback if downstream recording fails.
     */
    public CookingHistoryResponse confirmCooking(Long userId, String mealId, ConfirmCookingRequest request) {
        // 1. Idempotency check — prevent duplicate deductions
        Optional<CookingOperation> existingOp = operationRepository.findByIdempotencyKey(request.idempotencyKey());
        if (existingOp.isPresent()) {
            CookingOperation op = existingOp.get();
            if (op.getStatus() == OperationStatus.COMPLETED) {
                return historyRepository.findByOperationId(op.getId())
                        .map(h -> toResponse(h, OperationStatus.COMPLETED))
                        .orElseThrow(() -> new IllegalStateException("Completed operation missing history record"));
            }
            throw new IllegalStateException("A cooking operation with this idempotency key is already in state: " + op.getStatus());
        }

        // 2. Persist PENDING Saga operation
        CookingOperation op = new CookingOperation();
        op.setUserId(userId);
        op.setIdempotencyKey(request.idempotencyKey());
        op.setMealId(mealId);
        op.setStatus(OperationStatus.PENDING);
        op = operationRepository.save(op);

        // 3. Deduct quantities in Pantry Service
        PantryClient.DeductionSnapshot snapshot;
        try {
            List<PantryClient.DeductPayload.Item> items = request.deductions().stream()
                    .map(d -> new PantryClient.DeductPayload.Item(d.pantryItemId(), d.quantityToDeduct()))
                    .toList();
            snapshot = pantryClient.deduct(userId, new PantryClient.DeductPayload(items));
        } catch (Exception ex) {
            op.setStatus(OperationStatus.FAILED);
            op.setErrorMessage(truncate(ex.getMessage()));
            operationRepository.save(op);
            throw new IllegalStateException("Failed to update pantry inventory: " + ex.getMessage(), ex);
        }

        op.setStatus(OperationStatus.PANTRY_UPDATED);
        operationRepository.save(op);

        // 4. Record Cooking History & Notify Impact Service (with Saga compensation on failure)
        try {
            CookingHistory savedHistory = saveHistory(userId, op.getId(), mealId, request, snapshot);
            impactClient.recordCooking(userId, new ImpactClient.RecordCookingPayload(
                    request.idempotencyKey(),
                    mealId,
                    request.mealName(),
                    snapshot.items().size()
            ));

            op.setStatus(OperationStatus.COMPLETED);
            operationRepository.save(op);
            return toResponse(savedHistory, OperationStatus.COMPLETED);
        } catch (Exception ex) {
            log.error("Downstream cooking saga step failed for op {}; compensating pantry deduction", op.getId(), ex);
            try {
                pantryClient.restore(userId, snapshot);
                op.setStatus(OperationStatus.COMPENSATED);
                op.setErrorMessage(truncate("Compensated after error: " + ex.getMessage()));
            } catch (Exception compEx) {
                log.error("CRITICAL: Compensation failed for op {}", op.getId(), compEx);
                op.setStatus(OperationStatus.FAILED);
                op.setErrorMessage(truncate("Compensation failed: " + compEx.getMessage()));
            }
            operationRepository.save(op);
            throw new IllegalStateException("Cooking confirmation could not be completed and pantry changes were rolled back.", ex);
        }
    }

    @Transactional
    protected CookingHistory saveHistory(
            Long userId,
            Long operationId,
            String mealId,
            ConfirmCookingRequest request,
            PantryClient.DeductionSnapshot snapshot) {

        CookingHistory history = new CookingHistory();
        history.setUserId(userId);
        history.setOperationId(operationId);
        history.setMealId(mealId);
        history.setMealName(request.mealName());
        history.setThumbnail(request.thumbnail());
        history.setCuisine(request.cuisine());
        history.setCategory(request.category());
        history.setCookedAt(LocalDateTime.now());
        history.setItemsRescued(snapshot.items().size());

        List<RescuedIngredient> rescuedList = snapshot.items().stream().map(entry -> {
            RescuedIngredient ri = new RescuedIngredient();
            ri.setCookingHistory(history);
            ri.setPantryItemId(entry.pantryItemId());
            ri.setIngredientName(entry.ingredientName());
            ri.setDisplayName(entry.displayName());
            ri.setUnit(entry.unit());
            ri.setDeductedQuantity(entry.deductedQuantity());
            ri.setRemainingQuantity(entry.remainingQuantity());
            ri.setMarkedUsed("USED".equalsIgnoreCase(entry.newStatus()));
            ri.setUrgencyLevel(entry.urgencyLevel());
            return ri;
        }).toList();

        history.setRescuedIngredients(rescuedList);
        return historyRepository.save(history);
    }

    @Transactional(readOnly = true)
    public List<CookingHistoryResponse> getHistory(Long userId) {
        return historyRepository.findByUserIdOrderByCookedAtDesc(userId).stream()
                .map(h -> toResponse(h, OperationStatus.COMPLETED))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<CookingHistoryResponse> getHistoryById(Long userId, Long id) {
        return historyRepository.findByIdAndUserId(id, userId)
                .map(h -> toResponse(h, OperationStatus.COMPLETED));
    }

    private CookingHistoryResponse toResponse(CookingHistory h, OperationStatus status) {
        List<CookingHistoryResponse.RescuedIngredientDto> rescued = h.getRescuedIngredients().stream()
                .map(ri -> new CookingHistoryResponse.RescuedIngredientDto(
                        ri.getPantryItemId(),
                        ri.getIngredientName(),
                        ri.getDisplayName(),
                        ri.getUnit(),
                        ri.getDeductedQuantity(),
                        ri.getRemainingQuantity(),
                        ri.isMarkedUsed(),
                        ri.getUrgencyLevel()
                )).toList();

        return new CookingHistoryResponse(
                h.getId(),
                h.getMealId(),
                h.getMealName(),
                h.getThumbnail(),
                h.getCuisine(),
                h.getCategory(),
                h.getCookedAt(),
                h.getItemsRescued(),
                status.name(),
                rescued
        );
    }

    private String truncate(String msg) {
        if (msg == null) return null;
        return msg.length() > 480 ? msg.substring(0, 480) : msg;
    }
}
