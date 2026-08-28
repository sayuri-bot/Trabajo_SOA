package com.ic.CustomerMS.service;

import com.ic.CustomerMS.dto.request.CustomerRequestDTO;
import com.ic.CustomerMS.dto.response.CustomerResponseDTO;
import com.ic.CustomerMS.enums.CustomerType;

import java.util.List;

public interface CustomerService {

    // Operaciones CRUD principales
    CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO);
    CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO requestDTO);
    void deleteCustomer(Long id);

    // Consultas
    CustomerResponseDTO getCustomerById(Long id);
    CustomerResponseDTO getCustomerByDocumentNumber(String documentNumber);
    List<CustomerResponseDTO> getAllCustomers();
    List<CustomerResponseDTO> getCustomersByType(CustomerType customerType);
    List<CustomerResponseDTO> getActiveCustomers();

    // Validaciones auxiliares
    boolean existsByDocumentNumber(String documentNumber);
    boolean existsByEmail(String email);
}
