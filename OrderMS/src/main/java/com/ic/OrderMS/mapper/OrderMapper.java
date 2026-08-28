package com.ic.OrderMS.mapper;

import com.ic.OrderMS.dto.response.OrderDetailResponseDTO;
import com.ic.OrderMS.dto.response.OrderResponseDTO;
import com.ic.OrderMS.entity.Order;
import com.ic.OrderMS.entity.OrderDetail;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponseDTO toResponseDTO(Order order) {
        if (order == null) {
            return null;
        }

        return OrderResponseDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerId(order.getCustomerId())
                .customerName(order.getCustomerName())
                .deliveryAddress(order.getDeliveryAddress())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .notes(order.getNotes())
                .totalAmount(order.getTotalAmount())
                .details(toDetailResponseDTOList(order.getDetails()))
                .build();
    }

    private List<OrderDetailResponseDTO> toDetailResponseDTOList(List<OrderDetail> details) {
        if (details == null) {
            return List.of();
        }

        return details.stream()
                .map(this::toDetailResponseDTO)
                .collect(Collectors.toList());
    }

    private OrderDetailResponseDTO toDetailResponseDTO(OrderDetail detail) {
        return OrderDetailResponseDTO.builder()
                .id(detail.getId())
                .productId(detail.getProductId())
                .productSku(detail.getProductSku())
                .productName(detail.getProductName())
                .unitPrice(detail.getUnitPrice())
                .quantity(detail.getQuantity())
                .subtotal(detail.getSubtotal())
                .build();
    }
}
