package com.ic.OrderMS.dto.response;

import com.ic.OrderMS.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDTO {
    private Long id;
    private String orderNumber;
    private Long customerId;
    private String customerName;
    private String deliveryAddress;
    private LocalDateTime orderDate;
    private OrderStatus status;
    private String notes;
    private BigDecimal totalAmount;
    private List<OrderDetailResponseDTO> details;
}
