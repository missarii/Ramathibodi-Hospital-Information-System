package th.ac.mahidol.rama.his.order.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import th.ac.mahidol.rama.his.common.exception.DrugInteractionException;
import th.ac.mahidol.rama.his.common.exception.OrderValidationException;
import th.ac.mahidol.rama.his.order.domain.ClinicalOrder;
import th.ac.mahidol.rama.his.order.domain.OrderItem;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Drug interaction and allergy alert checker.
 *
 * <p>In production, this integrates with a clinical drug knowledge base
 * (e.g., Medi-Span, Micromedex, or a local Thai formulary database).
 * Here we implement the interface and business logic patterns.
 *
 * <p>Uses CompletableFuture for parallel checking (drug-drug + drug-allergy).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DrugInteractionChecker {

    /**
     * Checks the order for drug-drug interactions and drug-allergy conflicts.
     * Runs checks in parallel using CompletableFuture.
     *
     * @param order           the CPOE order being placed
     * @param patientAllergies list of patient allergen codes
     * @param currentDrugs    list of currently active drug codes for the patient
     */
    public void checkOrder(ClinicalOrder order,
                           List<String> patientAllergies,
                           List<String> currentDrugs) {
        if (order.getOrderType() != ClinicalOrder.OrderType.MEDICATION) {
            return; // Only check medication orders
        }

        CompletableFuture<Void> allergyCheck = CompletableFuture.runAsync(() ->
                checkAllergyConflicts(order.getItems(), patientAllergies));

        CompletableFuture<Void> interactionCheck = CompletableFuture.runAsync(() ->
                checkDrugDrugInteractions(order.getItems(), currentDrugs));

        // Wait for both checks to complete
        CompletableFuture.allOf(allergyCheck, interactionCheck).join();

        log.info("Drug interaction/allergy check passed for order: {}", order.getOrderNumber());
    }

    private void checkAllergyConflicts(List<OrderItem> items, List<String> allergenCodes) {
        items.stream()
                .filter(item -> allergenCodes.stream()
                        .anyMatch(allergen -> isAllergyConflict(item.getItemCode(), allergen)))
                .findFirst()
                .ifPresent(item -> {
                    throw new OrderValidationException(
                            "Drug-allergy conflict: Patient is allergic to " + item.getItemName()
                            + " (code: " + item.getItemCode() + ")");
                });
    }

    private void checkDrugDrugInteractions(List<OrderItem> newItems, List<String> currentDrugs) {
        for (OrderItem newItem : newItems) {
            for (String currentDrug : currentDrugs) {
                Optional<String> severity = lookupInteraction(newItem.getItemCode(), currentDrug);
                severity.ifPresent(sev -> {
                    if ("CONTRAINDICATED".equals(sev) || "SEVERE".equals(sev)) {
                        throw new DrugInteractionException(newItem.getItemName(), currentDrug, sev);
                    } else {
                        // MODERATE / MILD – log warning, allow with override
                        log.warn("Drug interaction [{} severity] between {} and {}",
                                sev, newItem.getItemName(), currentDrug);
                    }
                });
            }
        }
    }

    /**
     * Looks up allergy conflict in the knowledge base.
     * Placeholder implementation – replace with real formulary DB query.
     */
    private boolean isAllergyConflict(String drugCode, String allergenCode) {
        // In production: query drug_allergy_mapping table / external API
        return drugCode.equalsIgnoreCase(allergenCode);
    }

    /**
     * Returns interaction severity if found.
     * Placeholder – replace with real drug interaction database lookup.
     */
    private Optional<String> lookupInteraction(String drugCodeA, String drugCodeB) {
        // In production: query drug_interaction table with known severity levels
        return Optional.empty();
    }
}
