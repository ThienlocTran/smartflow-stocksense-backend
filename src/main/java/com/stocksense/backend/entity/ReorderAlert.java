package com.stocksense.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reorder_alerts", schema = "app")
@Getter
@Setter
@NoArgsConstructor
public class ReorderAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @Column(name = "alert_date", nullable = false)
    private LocalDate alertDate;

    @Column(name = "forecasted_stock")
    private BigDecimal forecastedStock;

    private Long threshold;

    // status: OPEN / RESOLVED
    @Column(nullable = false)
    private String status;

    @Column(name = "recommended_order_qty")
    private Long recommendedOrderQty;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
