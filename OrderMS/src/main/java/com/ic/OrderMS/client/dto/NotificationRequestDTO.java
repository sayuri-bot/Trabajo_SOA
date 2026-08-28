package com.ic.OrderMS.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Espeja el contrato de SimpleEmailRequest de NotificationMS (to, subject, body)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequestDTO {
    private String to;
    private String subject;
    private String body;
}
