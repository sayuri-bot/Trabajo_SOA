package com.ic.OrderMS.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Referencia al producto en ProductMS (no FK real, solo el ID)
    @Column(nullable = false)
    private Long productId;

    // Snapshot de los datos del producto al momento de la orden
    @Column(nullable = false, length = 12)
    private String productSku;

    @Column(nullable = false, length = 200)
    private String productName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private Integer quantity;

    // Calculado y almacenado: unitPrice * quantity
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
}
