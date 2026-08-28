package com.ic.OrderMS.service.impl;

import com.ic.OrderMS.client.CustomerClient;
import com.ic.OrderMS.client.NotificationClient;
import com.ic.OrderMS.client.ProductClient;
import com.ic.OrderMS.client.dto.CustomerExternalDTO;
import com.ic.OrderMS.client.dto.ProductExternalDTO;
import com.ic.OrderMS.dto.request.OrderDetailRequestDTO;
import com.ic.OrderMS.dto.request.OrderRequestDTO;
import com.ic.OrderMS.dto.response.OrderResponseDTO;
import com.ic.OrderMS.entity.Order;
import com.ic.OrderMS.entity.OrderDetail;
import com.ic.OrderMS.enums.OrderStatus;
import com.ic.OrderMS.exception.ResourceNotFoundException;
import com.ic.OrderMS.mapper.OrderMapper;
import com.ic.OrderMS.repository.OrderRepository;
import com.ic.OrderMS.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final CustomerClient customerClient;
    private final ProductClient productClient;
    private final NotificationClient notificationClient;

    @Override
    public OrderResponseDTO createOrder(OrderRequestDTO requestDTO) {
        log.info("Creando orden para cliente ID: {}", requestDTO.getCustomerId());

        // 1. Validar cliente en CustomerMS y capturar snapshot
        CustomerExternalDTO customer = customerClient.getCustomerById(requestDTO.getCustomerId());

        if (!Boolean.TRUE.equals(customer.getActive())) {
            throw new IllegalArgumentException(
                    String.format("El cliente '%s' no está activo", customer.getDisplayName())
            );
        }

        // 2. Validar productos en ProductMS, calcular subtotales y construir detalles
        List<OrderDetail> details = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderDetailRequestDTO detailRequest : requestDTO.getDetails()) {
            ProductExternalDTO product = productClient.getProductById(detailRequest.getProductId());

            if (!Boolean.TRUE.equals(product.getAvailable())) {
                throw new IllegalArgumentException(
                        String.format("El producto '%s' no está disponible para la venta", product.getName())
                );
            }

            if (detailRequest.getQuantity() > product.getStock()) {
                throw new IllegalArgumentException(
                        String.format("Stock insuficiente para '%s'. Disponible: %d, solicitado: %d",
                                product.getName(), product.getStock(), detailRequest.getQuantity())
                );
            }

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(detailRequest.getQuantity()));

            totalAmount = totalAmount.add(subtotal);

            details.add(OrderDetail.builder()
                    .productId(product.getId())
                    .productSku(product.getSku())
                    .productName(product.getName())
                    .unitPrice(product.getPrice())
                    .quantity(detailRequest.getQuantity())
                    .subtotal(subtotal)
                    .build());
        }

        // 3. Construir la orden
        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .customerId(customer.getId())
                .customerName(customer.getDisplayName())
                .customerEmail(customer.getEmail())
                .deliveryAddress(customer.getDeliveryAddress())
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDIENTE)
                .notes(requestDTO.getNotes())
                .totalAmount(totalAmount)
                .details(new ArrayList<>())
                .build();

        // 4. Asociar cada detalle a la orden (relación bidireccional)
        for (OrderDetail detail : details) {
            detail.setOrder(order);
            order.getDetails().add(detail);
        }

        Order savedOrder = orderRepository.save(order);
        log.info("Orden creada exitosamente: {}", savedOrder.getOrderNumber());

        notificationClient.sendEmail(
                savedOrder.getCustomerEmail(),
                "Confirmación de tu pedido " + savedOrder.getOrderNumber(),
                buildOrderCreatedEmailBody(savedOrder)
        );

        return orderMapper.toResponseDTO(savedOrder);
    }

    @Override
    public OrderResponseDTO updateOrderStatus(Long id, OrderStatus newStatus) {
        log.info("Actualizando estado de orden ID: {} → {}", id, newStatus);

        Order order = findOrderOrThrow(id);

        if (OrderStatus.ENTREGADO.equals(order.getStatus()) ||
                OrderStatus.CANCELADO.equals(order.getStatus())) {
            throw new IllegalArgumentException(
                    String.format("No se puede cambiar el estado de una orden %s", order.getStatus())
            );
        }

        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        log.info("Estado de orden {} actualizado a: {}", updatedOrder.getOrderNumber(), newStatus);

        notificationClient.sendEmail(
                updatedOrder.getCustomerEmail(),
                "Actualización de tu pedido " + updatedOrder.getOrderNumber(),
                buildOrderStatusChangedEmailBody(updatedOrder)
        );

        return orderMapper.toResponseDTO(updatedOrder);
    }

    @Override
    public void deleteOrder(Long id) {
        log.info("Intentando eliminar orden ID: {}", id);

        Order order = findOrderOrThrow(id);

        if (!OrderStatus.PENDIENTE.equals(order.getStatus())) {
            throw new IllegalArgumentException(
                    "Solo se pueden eliminar órdenes en estado PENDIENTE"
            );
        }

        orderRepository.deleteById(id);
        log.info("Orden {} eliminada exitosamente", order.getOrderNumber());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id) {
        log.info("Buscando orden por ID: {}", id);
        return orderMapper.toResponseDTO(findOrderOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderByOrderNumber(String orderNumber) {
        log.info("Buscando orden por número: {}", orderNumber);

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró la orden con número: %s", orderNumber)
                ));

        return orderMapper.toResponseDTO(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {
        log.info("Listando todas las órdenes");

        return orderRepository.findAll().stream()
                .map(orderMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getOrdersByCustomerId(Long customerId) {
        log.info("Listando órdenes del cliente ID: {}", customerId);

        return orderRepository.findByCustomerId(customerId).stream()
                .map(orderMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getOrdersByStatus(OrderStatus status) {
        log.info("Listando órdenes con estado: {}", status);

        return orderRepository.findByStatus(status).stream()
                .map(orderMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    private Order findOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró la orden con ID: %d", id)
                ));
    }

    private String generateOrderNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return String.format("ORD-%s-%s", datePart, randomPart);
    }

    private String buildOrderCreatedEmailBody(Order order) {
        StringBuilder items = new StringBuilder("<ul>");
        for (OrderDetail detail : order.getDetails()) {
            items.append(String.format(
                    "<li>%s x%d - S/ %s</li>",
                    detail.getProductName(), detail.getQuantity(), detail.getSubtotal()
            ));
        }
        items.append("</ul>");

        return String.format(
                "<p>Hola %s,</p>" +
                        "<p>Hemos recibido tu pedido <b>%s</b> por un total de <b>S/ %s</b>.</p>" +
                        "%s" +
                        "<p>Dirección de entrega: %s</p>",
                order.getCustomerName(), order.getOrderNumber(), order.getTotalAmount(),
                items, order.getDeliveryAddress()
        );
    }

    private String buildOrderStatusChangedEmailBody(Order order) {
        return String.format(
                "<p>Hola %s,</p>" +
                        "<p>Tu pedido <b>%s</b> cambió de estado a: <b>%s</b>.</p>",
                order.getCustomerName(), order.getOrderNumber(), order.getStatus()
        );
    }
}
