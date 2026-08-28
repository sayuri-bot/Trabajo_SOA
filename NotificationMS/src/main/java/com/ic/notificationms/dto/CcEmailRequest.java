package com.ic.notificationms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CcEmailRequest(
        @NotBlank @Email String to,
        @NotEmpty List<@NotBlank @Email String> cc,
        @NotBlank String subject,
        @NotBlank String body
) {
}
