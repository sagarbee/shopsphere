package com.shopsphere.order.client;

import com.shopsphere.order.dto.ProductDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class ProductClient {

    private final RestClient client;

    public ProductClient(@Value("${app.product-service.url}") String baseUrl){
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build());
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public ProductDto getProduct(Long productId){
        try {
            ProductDto product = client.get().uri("/api/products/dto/{id}", productId).retrieve().body(ProductDto.class);
            if (product == null){
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Empty response from product service");
            }
            return product;
        }catch (HttpClientErrorException.NotFound e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + productId + " not found");
        }catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service is unavailable, try again later");
        }
    }

}
