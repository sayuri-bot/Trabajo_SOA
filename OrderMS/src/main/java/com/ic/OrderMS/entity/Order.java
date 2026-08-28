package com.ic.OrderMS.entity;

import com.ic.OrderMS.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String orderNumber;

    // Referencia al cliente en CustomerMS (no FK real, solo el ID)
    @Column(nullable = false)
    private Long customerId;

    // Snapshot del nombre del cliente al momento de la orden
    @Column(nullable = false, length = 200)
    private String customerName;

    // Snapshot de la dirección de entrega al momento de la orden
    @Column(nullable = false, length = 300)
    private String deliveryAddress;

    // Snapshot del email del cliente, usado para notificarle por correo (NotificationMS)
    @Column(length = 150)
    private String customerEmail;

    @Column(nullable = false)
    private LocalDateTime orderDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<OrderDetail> details = new ArrayList<>();
}
