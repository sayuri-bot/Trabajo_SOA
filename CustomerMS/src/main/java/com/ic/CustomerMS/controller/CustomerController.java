package com.ic.CustomerMS.controller;

import com.ic.CustomerMS.dto.request.CustomerRequestDTO;
import com.ic.CustomerMS.dto.response.CustomerResponseDTO;
import com.ic.CustomerMS.enums.CustomerType;
import com.ic.CustomerMS.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponseDTO> createCustomer(
            @Valid @RequestBody CustomerRequestDTO requestDTO) {
        log.info("POST /api/v1/customers - Crear cliente con documento: {}", requestDTO.getDocumentNumber());
        CustomerResponseDTO response = customerService.createCustomer(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequestDTO requestDTO) {
        log.info("PUT /api/v1/customers/{} - Actualizar cliente", id);
        CustomerResponseDTO response = customerService.updateCustomer(id, requestDTO);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        log.info("DELETE /api/v1/customers/{} - Eliminar cliente", id);
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomerById(@PathVariable Long id) {
        log.info("GET /api/v1/customers/{} - Buscar por ID", id);
        CustomerResponseDTO response = customerService.getCustomerById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/document/{documentNumber}")
    public ResponseEntity<CustomerResponseDTO> getCustomerByDocumentNumber(
            @PathVariable String documentNumber) {
        log.info("GET /api/v1/customers/document/{} - Buscar por documento", documentNumber);
        CustomerResponseDTO response = customerService.getCustomerByDocumentNumber(documentNumber);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponseDTO>> getAllCustomers() {
        log.info("GET /api/v1/customers - Listar todos los clientes");
        List<CustomerResponseDTO> responses = customerService.getAllCustomers();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/type/{customerType}")
    public ResponseEntity<List<CustomerResponseDTO>> getCustomersByType(
            @PathVariable CustomerType customerType) {
        log.info("GET /api/v1/customers/type/{} - Listar por tipo", customerType);
        List<CustomerResponseDTO> responses = customerService.getCustomersByType(customerType);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/active")
    public ResponseEntity<List<CustomerResponseDTO>> getActiveCustomers() {
        log.info("GET /api/v1/customers/active - Listar clientes activos");
        List<CustomerResponseDTO> responses = customerService.getActiveCustomers();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/check-document")
    public ResponseEntity<Boolean> existsByDocumentNumber(@RequestParam String documentNumber) {
        log.info("GET /api/v1/customers/check-document?documentNumber={} - Verificar existencia", documentNumber);
        boolean exists = customerService.existsByDocumentNumber(documentNumber);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/check-email")
    public ResponseEntity<Boolean> existsByEmail(@RequestParam String email) {
        log.info("GET /api/v1/customers/check-email?email={} - Verificar existencia", email);
        boolean exists = customerService.existsByEmail(email);
        return ResponseEntity.ok(exists);
    }
}
