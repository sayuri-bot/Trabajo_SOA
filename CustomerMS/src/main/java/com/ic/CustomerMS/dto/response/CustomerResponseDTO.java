package com.ic.CustomerMS.dto.response;

import com.ic.CustomerMS.enums.CustomerType;
import com.ic.CustomerMS.enums.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponseDTO {
    private Long id;
    private DocumentType documentType;
    private String documentNumber;
    private CustomerType customerType;
    private String firstName;
    private String lastName;
    private String companyName;
    private String email;
    private String phone;
    private String deliveryAddress;
    private Boolean active;

    // Campos calculados por el Mapper
    private String displayName;       // firstName + lastName (NATURAL) o companyName (JURIDICO)
    private String documentDisplay;   // "DNI: 12345678" o "RUC: 20123456789"
}
