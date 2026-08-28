package com.ic.OrderMS.service;

import com.ic.OrderMS.dto.request.OrderRequestDTO;
import com.ic.OrderMS.dto.response.OrderResponseDTO;
import com.ic.OrderMS.enums.OrderStatus;

import java.util.List;

public interface OrderService {

    // Operaciones principales
    OrderResponseDTO createOrder(OrderRequestDTO requestDTO);
    OrderResponseDTO updateOrderStatus(Long id, OrderStatus newStatus);
    void deleteOrder(Long id);

    // Consultas
    OrderResponseDTO getOrderById(Long id);
    OrderResponseDTO getOrderByOrderNumber(String orderNumber);
    List<OrderResponseDTO> getAllOrders();
    List<OrderResponseDTO> getOrdersByCustomerId(Long customerId);
    List<OrderResponseDTO> getOrdersByStatus(OrderStatus status);
}
