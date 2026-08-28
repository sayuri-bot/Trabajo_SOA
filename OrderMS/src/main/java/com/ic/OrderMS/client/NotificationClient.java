package com.ic.OrderMS.client;

import com.ic.OrderMS.client.dto.NotificationRequestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationClient {

    private final RestTemplate restTemplate;

    @Value("${services.notification-ms.url}")
    private String notificationMsUrl;

    // A diferencia de CustomerClient/ProductClient, esta llamada NO es crítica:
    // si NotificationMS falla o está caído, la orden ya se guardó y no debe fallar por esto.
    public void sendEmail(String to, String subject, String body) {
        String url = notificationMsUrl + "/api/emails/simple";
        NotificationRequestDTO request = NotificationRequestDTO.builder()
                .to(to)
                .subject(subject)
                .body(body)
                .build();

        log.info("Notificando a NotificationMS: POST {} (to={})", url, to);

        try {
            restTemplate.postForEntity(url, request, Void.class);
        } catch (RestClientException e) {
            log.warn("No se pudo enviar la notificación por correo a {}: {}", to, e.getMessage());
        }
    }
}
