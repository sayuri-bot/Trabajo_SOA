package com.ic.notificationms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SimpleEmailRequest(
        @NotBlank @Email String to,
        @NotBlank String subject,
        @NotBlank String body
) {
}
