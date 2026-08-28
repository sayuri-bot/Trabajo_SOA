package com.ic.CustomerMS.dto.request;

import com.ic.CustomerMS.enums.CustomerType;
import com.ic.CustomerMS.enums.DocumentType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequestDTO {

    @NotNull(message = "El tipo de documento es obligatorio")
    private DocumentType documentType;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 8, max = 15, message = "El número de documento debe tener entre 8 y 15 caracteres")
    @Pattern(regexp = "^[A-Z0-9]+$", message = "El número de documento solo puede contener letras mayúsculas y números")
    private String documentNumber;

    @NotNull(message = "El tipo de cliente es obligatorio")
    private CustomerType customerType;

    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String firstName;

    @Size(max = 100, message = "El apellido no puede exceder 100 caracteres")
    private String lastName;

    @Size(max = 200, message = "La razón social no puede exceder 200 caracteres")
    private String companyName;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato válido")
    @Size(max = 255, message = "El email no puede exceder 255 caracteres")
    private String email;

    @Pattern(regexp = "^[0-9]{7,15}$", message = "El teléfono debe contener entre 7 y 15 dígitos numéricos")
    private String phone;

    @NotBlank(message = "La dirección de entrega es obligatoria")
    @Size(min = 5, max = 300, message = "La dirección debe tener entre 5 y 300 caracteres")
    private String deliveryAddress;

    @NotNull(message = "El estado activo es obligatorio")
    private Boolean active;
}
