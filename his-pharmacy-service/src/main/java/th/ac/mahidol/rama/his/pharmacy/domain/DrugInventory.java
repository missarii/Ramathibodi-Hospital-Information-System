package th.ac.mahidol.rama.his.pharmacy.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Drug inventory item.
 * Tracks stock levels, reorder points, and expiry dates.
 */
@Entity
@Table(name = "drug_inventory", indexes = {
    @Index(name = "idx_inv_drug_code", columnList = "drug_code"),
    @Index(name = "idx_inv_location", columnList = "location_code"),
    @Index(name = "idx_inv_expiry", columnList = "expiry_date"),
    @Index(name = "idx_inv_batch", columnList = "batch_number")
})
@Getter
@Setter
@NoArgsConstructor
public class DrugInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "drug_code", nullable = false, length = 30)
    private String drugCode;

    @Column(name = "drug_name", nullable = false, length = 200)
    private String drugName;

    @Column(name = "generic_name", length = 200)
    private String genericName;

    @Column(name = "dosage_form", length = 50)
    private String dosageForm; // TABLET, CAPSULE, INJECTION, SYRUP, CREAM

    @Column(name = "strength", length = 50)
    private String strength; // e.g. "500mg", "250mg/5ml"

    @Column(name = "unit", length = 20)
    private String unit; // TAB, VIAL, ML, GM

    @Column(name = "location_code", nullable = false, length = 20)
    private String locationCode; // Pharmacy location code

    @Column(name = "batch_number", length = 50)
    private String batchNumber;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "quantity_on_hand", precision = 12, scale = 2, nullable = false)
    private BigDecimal quantityOnHand = BigDecimal.ZERO;

    @Column(name = "quantity_reserved", precision = 12, scale = 2)
    private BigDecimal quantityReserved = BigDecimal.ZERO;

    @Column(name = "reorder_level", precision = 12, scale = 2)
    private BigDecimal reorderLevel;

    @Column(name = "maximum_stock", precision = 12, scale = 2)
    private BigDecimal maximumStock;

    @Column(name = "unit_cost", precision = 12, scale = 4)
    private BigDecimal unitCost;

    @Column(name = "unit_price", precision = 12, scale = 4)
    private BigDecimal unitPrice;

    @Column(name = "supplier_code", length = 30)
    private String supplierCode;

    @Version
    private Long version;

    public BigDecimal getAvailableQuantity() {
        return quantityOnHand.subtract(quantityReserved != null ? quantityReserved : BigDecimal.ZERO);
    }

    public boolean isBelowReorderLevel() {
        return reorderLevel != null && quantityOnHand.compareTo(reorderLevel) <= 0;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }
}
