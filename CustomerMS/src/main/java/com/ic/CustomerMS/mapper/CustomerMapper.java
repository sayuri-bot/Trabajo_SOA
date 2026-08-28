package com.ic.CustomerMS.mapper;

import com.ic.CustomerMS.dto.request.CustomerRequestDTO;
import com.ic.CustomerMS.dto.response.CustomerResponseDTO;
import com.ic.CustomerMS.entity.Customer;
import com.ic.CustomerMS.enums.CustomerType;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerRequestDTO requestDTO) {
        if (requestDTO == null) {
            return null;
        }

        return Customer.builder()
                .documentType(requestDTO.getDocumentType())
                .documentNumber(requestDTO.getDocumentNumber())
                .customerType(requestDTO.getCustomerType())
                .firstName(requestDTO.getFirstName())
                .lastName(requestDTO.getLastName())
                .companyName(requestDTO.getCompanyName())
                .email(requestDTO.getEmail())
                .phone(requestDTO.getPhone())
                .deliveryAddress(requestDTO.getDeliveryAddress())
                .active(requestDTO.getActive())
                .build();
    }

    public CustomerResponseDTO toResponseDTO(Customer customer) {
        if (customer == null) {
            return null;
        }

        return CustomerResponseDTO.builder()
                .id(customer.getId())
                .documentType(customer.getDocumentType())
                .documentNumber(customer.getDocumentNumber())
                .customerType(customer.getCustomerType())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .companyName(customer.getCompanyName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .deliveryAddress(customer.getDeliveryAddress())
                .active(customer.getActive())
                .displayName(buildDisplayName(customer))
                .documentDisplay(buildDocumentDisplay(customer))
                .build();
    }

    public void updateEntityFromRequest(CustomerRequestDTO requestDTO, Customer customer) {
        if (requestDTO == null || customer == null) {
            return;
        }

        customer.setDocumentType(requestDTO.getDocumentType());
        customer.setDocumentNumber(requestDTO.getDocumentNumber());
        customer.setCustomerType(requestDTO.getCustomerType());
        customer.setFirstName(requestDTO.getFirstName());
        customer.setLastName(requestDTO.getLastName());
        customer.setCompanyName(requestDTO.getCompanyName());
        customer.setEmail(requestDTO.getEmail());
        customer.setPhone(requestDTO.getPhone());
        customer.setDeliveryAddress(requestDTO.getDeliveryAddress());
        customer.setActive(requestDTO.getActive());
    }

    private String buildDisplayName(Customer customer) {
        if (CustomerType.JURIDICO.equals(customer.getCustomerType())) {
            return customer.getCompanyName();
        }
        return String.format("%s %s",
                customer.getFirstName() != null ? customer.getFirstName() : "",
                customer.getLastName() != null ? customer.getLastName() : "").trim();
    }

    private String buildDocumentDisplay(Customer customer) {
        return String.format("%s: %s",
                customer.getDocumentType().name(),
                customer.getDocumentNumber());
    }
}
