package com.ic.OrderMS.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

// Representa solo los campos que OrderMS necesita de la respuesta de CustomerMS
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerExternalDTO {
    private Long id;
    private String displayName;
    private String documentDisplay;
    private String email;
    private String deliveryAddress;
    private Boolean active;
}
