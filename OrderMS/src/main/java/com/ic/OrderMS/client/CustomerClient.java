package com.ic.OrderMS.client;

import com.ic.OrderMS.client.dto.CustomerExternalDTO;
import com.ic.OrderMS.exception.ResourceNotFoundException;
import com.ic.OrderMS.exception.ServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomerClient {

    private final RestTemplate restTemplate;

    @Value("${services.customer-ms.url}")
    private String customerMsUrl;

    public CustomerExternalDTO getCustomerById(Long customerId) {
        String url = customerMsUrl + "/api/v1/customers/" + customerId;
        log.info("Consultando CustomerMS: GET {}", url);

        try {
            return restTemplate.getForObject(url, CustomerExternalDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException(
                    String.format("No se encontró el cliente con ID: %d en CustomerMS", customerId)
            );
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException(
                    "CustomerMS no está disponible. Intente más tarde."
            );
        }
    }
}
