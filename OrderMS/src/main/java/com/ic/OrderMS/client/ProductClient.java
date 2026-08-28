package com.ic.OrderMS.client;

import com.ic.OrderMS.client.dto.ProductExternalDTO;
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
public class ProductClient {

    private final RestTemplate restTemplate;

    @Value("${services.product-ms.url}")
    private String productMsUrl;

    public ProductExternalDTO getProductById(Long productId) {
        String url = productMsUrl + "/api/v1/products/" + productId;
        log.info("Consultando ProductMS: GET {}", url);

        try {
            return restTemplate.getForObject(url, ProductExternalDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException(
                    String.format("No se encontró el producto con ID: %d en ProductMS", productId)
            );
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException(
                    "ProductMS no está disponible. Intente más tarde."
            );
        }
    }
}
