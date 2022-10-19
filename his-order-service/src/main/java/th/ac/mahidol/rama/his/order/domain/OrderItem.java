package th.ac.mahidol.rama.his.order.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Individual item within a CPOE order.
 * For medication orders: drug code, dose, route, frequency.
 * For lab orders: test code.
 * For imaging: modality and body part.
 */
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private ClinicalOrder clinicalOrder;

    @Column(name = "item_code", nullable = false, length = 50)
    private String itemCode;

    @Column(name = "item_name", nullable = false, length = 200)
    private String itemName;

    @Column(name = "dose", precision = 10, scale = 3)
    private BigDecimal dose;

    @Column(name = "dose_unit", length = 20)
    private String doseUnit; // mg, ml, mcg

    @Column(name = "route", length = 30)
    private String route; // PO, IV, IM, SC, TOP

    @Column(name = "frequency", length = 30)
    private String frequency; // OD, BID, TID, QID, PRN, Q6H

    @Column(name = "duration_days")
    private Integer durationDays;

    @Column(name = "quantity", precision = 10, scale = 2)
    private BigDecimal quantity;

    @Column(name = "special_instructions", length = 500)
    private String specialInstructions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemStatus status = ItemStatus.PENDING;

    public enum ItemStatus { PENDING, DISPENSED, RESULTED, COMPLETED, CANCELLED }
}
