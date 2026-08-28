package com.ic.CustomerMS.service.impl;

import com.ic.CustomerMS.dto.request.CustomerRequestDTO;
import com.ic.CustomerMS.dto.response.CustomerResponseDTO;
import com.ic.CustomerMS.entity.Customer;
import com.ic.CustomerMS.enums.CustomerType;
import com.ic.CustomerMS.exception.DuplicateResourceException;
import com.ic.CustomerMS.exception.ResourceNotFoundException;
import com.ic.CustomerMS.mapper.CustomerMapper;
import com.ic.CustomerMS.repository.CustomerRepository;
import com.ic.CustomerMS.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    public CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO) {
        log.info("Intentando crear cliente con documento: {}", requestDTO.getDocumentNumber());

        validateBusinessRules(requestDTO);

        if (customerRepository.existsByDocumentNumber(requestDTO.getDocumentNumber())) {
            throw new DuplicateResourceException(
                    String.format("Ya existe un cliente con el documento: %s", requestDTO.getDocumentNumber())
            );
        }

        if (customerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException(
                    String.format("Ya existe un cliente con el email: %s", requestDTO.getEmail())
            );
        }

        Customer customer = customerMapper.toEntity(requestDTO);
        Customer savedCustomer = customerRepository.save(customer);

        log.info("Cliente creado exitosamente con ID: {}", savedCustomer.getId());

        return customerMapper.toResponseDTO(savedCustomer);
    }

    @Override
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO requestDTO) {
        log.info("Intentando actualizar cliente con ID: {}", id);

        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró el cliente con ID: %d", id)
                ));

        validateBusinessRules(requestDTO);

        if (!existingCustomer.getDocumentNumber().equals(requestDTO.getDocumentNumber()) &&
                customerRepository.existsByDocumentNumber(requestDTO.getDocumentNumber())) {
            throw new DuplicateResourceException(
                    String.format("El documento %s ya está registrado por otro cliente", requestDTO.getDocumentNumber())
            );
        }

        if (!existingCustomer.getEmail().equals(requestDTO.getEmail()) &&
                customerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException(
                    String.format("El email %s ya está registrado por otro cliente", requestDTO.getEmail())
            );
        }

        customerMapper.updateEntityFromRequest(requestDTO, existingCustomer);
        Customer updatedCustomer = customerRepository.save(existingCustomer);

        log.info("Cliente actualizado exitosamente con ID: {}", updatedCustomer.getId());

        return customerMapper.toResponseDTO(updatedCustomer);
    }

    @Override
    public void deleteCustomer(Long id) {
        log.info("Intentando eliminar cliente con ID: {}", id);

        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    String.format("No se encontró el cliente con ID: %d", id)
            );
        }

        customerRepository.deleteById(id);
        log.info("Cliente eliminado exitosamente con ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomerById(Long id) {
        log.info("Buscando cliente por ID: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró el cliente con ID: %d", id)
                ));

        return customerMapper.toResponseDTO(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomerByDocumentNumber(String documentNumber) {
        log.info("Buscando cliente por documento: {}", documentNumber);

        Customer customer = customerRepository.findByDocumentNumber(documentNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró el cliente con documento: %s", documentNumber)
                ));

        return customerMapper.toResponseDTO(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> getAllCustomers() {
        log.info("Listando todos los clientes");

        return customerRepository.findAll().stream()
                .map(customerMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> getCustomersByType(CustomerType customerType) {
        log.info("Listando clientes por tipo: {}", customerType);

        return customerRepository.findByCustomerType(customerType).stream()
                .map(customerMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> getActiveCustomers() {
        log.info("Listando clientes activos");

        return customerRepository.findByActiveTrue().stream()
                .map(customerMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByDocumentNumber(String documentNumber) {
        return customerRepository.existsByDocumentNumber(documentNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return customerRepository.existsByEmail(email);
    }

    // Valida que los campos obligatorios coincidan con el tipo de cliente
    private void validateBusinessRules(CustomerRequestDTO requestDTO) {
        if (CustomerType.NATURAL.equals(requestDTO.getCustomerType())) {
            if (requestDTO.getFirstName() == null || requestDTO.getFirstName().isBlank()) {
                throw new IllegalArgumentException("El nombre es obligatorio para clientes de tipo NATURAL");
            }
            if (requestDTO.getLastName() == null || requestDTO.getLastName().isBlank()) {
                throw new IllegalArgumentException("El apellido es obligatorio para clientes de tipo NATURAL");
            }
        }

        if (CustomerType.JURIDICO.equals(requestDTO.getCustomerType())) {
            if (requestDTO.getCompanyName() == null || requestDTO.getCompanyName().isBlank()) {
                throw new IllegalArgumentException("La razón social es obligatoria para clientes de tipo JURIDICO");
            }
        }
    }
}
