package com.rasahub.order_pos_service.integration.inventory;

import com.rasahub.order_pos_service.integration.inventory.dto.BranchProductResponse;
import com.rasahub.order_pos_service.integration.inventory.dto.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import com.rasahub.order_pos_service.integration.inventory.dto.ProductVariantResponse;

import java.time.Duration;

@Service
public class ProductInventoryClient {

    private final RestClient restClient;

    public ProductInventoryClient(
            RestClient.Builder restClientBuilder,
            @Value("${services.inventory.base-url}")
            String inventoryBaseUrl
    ) {

        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(Duration.ofSeconds(3));

        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = restClientBuilder
                .baseUrl(inventoryBaseUrl)
                .requestFactory(requestFactory)
                .build();
    }


    public ProductResponse getProductById(
            Long productId,
            String staffJwt
    ) {

        validateProductRequest(productId, staffJwt);

        try {

            ProductResponse product = restClient.get()
                    .uri("/api/v1/products/{id}", productId)
                    .headers(headers ->
                            headers.setBearerAuth(staffJwt)
                    )
                    .retrieve()
                    .body(ProductResponse.class);

            validateProductResponse(product, productId);

            return product;

        } catch (HttpClientErrorException.Unauthorized ex) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired staff token",
                    ex
            );

        } catch (HttpClientErrorException.Forbidden ex) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied to product information",
                    ex
            );

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found with ID: " + productId,
                    ex
            );

        } catch (HttpServerErrorException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Product service returned a server error",
                    ex
            );

        } catch (ResourceAccessException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to connect to product service",
                    ex
            );
        }
    }


    public BranchProductResponse getBranchProduct(
            Long branchId,
            Long productId,
            String staffJwt
    ) {

        validateBranchProductRequest(
                branchId,
                productId,
                staffJwt
        );

        try {

            BranchProductResponse branchProduct = restClient.get()
                    .uri(
                            "/api/v1/branch-products/branch/{branchId}/product/{productId}",
                            branchId,
                            productId
                    )
                    .headers(headers ->
                            headers.setBearerAuth(staffJwt)
                    )
                    .retrieve()
                    .body(BranchProductResponse.class);

            validateBranchProductResponse(
                    branchProduct,
                    branchId
            );

            return branchProduct;

        } catch (HttpClientErrorException.Unauthorized ex) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired staff token",
                    ex
            );

        } catch (HttpClientErrorException.Forbidden ex) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied to branch product information",
                    ex
            );

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product is not assigned to the selected branch",
                    ex
            );

        } catch (HttpServerErrorException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Product service returned a server error",
                    ex
            );

        } catch (ResourceAccessException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to connect to product service",
                    ex
            );
        }
    }


    private void validateProductRequest(
            Long productId,
            String staffJwt
    ) {

        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException(
                    "Valid product ID is required"
            );
        }

        if (staffJwt == null || staffJwt.isBlank()) {
            throw new IllegalArgumentException(
                    "Staff JWT is required"
            );
        }
    }


    private void validateBranchProductRequest(
            Long branchId,
            Long productId,
            String staffJwt
    ) {

        if (branchId == null || branchId <= 0) {
            throw new IllegalArgumentException(
                    "Valid branch ID is required"
            );
        }

        validateProductRequest(productId, staffJwt);
    }


    private void validateProductResponse(
            ProductResponse product,
            Long productId
    ) {

        if (product == null) {
            throw new IllegalStateException(
                    "Product service returned an empty response"
            );
        }

        if (!productId.equals(product.id())) {
            throw new IllegalStateException(
                    "Product ID mismatch"
            );
        }

        if (product.productCode() == null ||
                product.productCode().isBlank()) {
            throw new IllegalStateException(
                    "Product code is missing"
            );
        }

        if (product.name() == null ||
                product.name().isBlank()) {
            throw new IllegalStateException(
                    "Product name is missing"
            );
        }

        if (product.active() == null) {
            throw new IllegalStateException(
                    "Product active status is missing"
            );
        }

        if (!product.active()) {
            throw new IllegalArgumentException(
                    "Product is inactive"
            );
        }
    }


    private void validateBranchProductResponse(
            BranchProductResponse branchProduct,
            Long branchId
    ) {

        if (branchProduct == null) {
            throw new IllegalStateException(
                    "Branch product response is empty"
            );
        }

        if (branchProduct.id() == null ||
                branchProduct.id() <= 0) {
            throw new IllegalStateException(
                    "Invalid branch product ID"
            );
        }

        if (!branchId.equals(branchProduct.branchId())) {
            throw new IllegalStateException(
                    "Branch ID mismatch"
            );
        }

        if (branchProduct.productCode() == null ||
                branchProduct.productCode().isBlank()) {
            throw new IllegalStateException(
                    "Branch product code is missing"
            );
        }

        if (branchProduct.productName() == null ||
                branchProduct.productName().isBlank()) {
            throw new IllegalStateException(
                    "Branch product name is missing"
            );
        }

        if (branchProduct.available() == null) {
            throw new IllegalStateException(
                    "Product availability status is missing"
            );
        }

        if (!branchProduct.available()) {
            throw new IllegalArgumentException(
                    "Product is unavailable at the selected branch"
            );
        }
    }

    public ProductVariantResponse getProductVariantById(
            Long variantId,
            String staffJwt
    ) {

        validateProductVariantRequest(variantId, staffJwt);

        try {

            ProductVariantResponse variant = restClient.get()
                    .uri("/api/v1/product-variants/{id}", variantId)
                    .headers(headers ->
                            headers.setBearerAuth(staffJwt)
                    )
                    .retrieve()
                    .body(ProductVariantResponse.class);

            validateProductVariantResponse(variant, variantId);

            return variant;

        } catch (HttpClientErrorException.Unauthorized ex) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired staff token",
                    ex
            );

        } catch (HttpClientErrorException.Forbidden ex) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied to product variant information",
                    ex
            );

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product variant not found with ID: " + variantId,
                    ex
            );

        } catch (HttpServerErrorException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Product service returned a server error",
                    ex
            );

        } catch (ResourceAccessException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to connect to product service",
                    ex
            );
        }
    }


    private void validateProductVariantRequest(
            Long variantId,
            String staffJwt
    ) {

        if (variantId == null || variantId <= 0) {
            throw new IllegalArgumentException(
                    "Valid product variant ID is required"
            );
        }

        if (staffJwt == null || staffJwt.isBlank()) {
            throw new IllegalArgumentException(
                    "Staff JWT is required"
            );
        }
    }


    private void validateProductVariantResponse(
            ProductVariantResponse variant,
            Long variantId
    ) {

        if (variant == null) {
            throw new IllegalStateException(
                    "Product variant response is empty"
            );
        }

        if (!variantId.equals(variant.id())) {
            throw new IllegalStateException(
                    "Product variant ID mismatch"
            );
        }

        if (variant.variantCode() == null ||
                variant.variantCode().isBlank()) {
            throw new IllegalStateException(
                    "Product variant code is missing"
            );
        }

        if (variant.productCode() == null ||
                variant.productCode().isBlank()) {
            throw new IllegalStateException(
                    "Product code is missing"
            );
        }

        if (variant.productName() == null ||
                variant.productName().isBlank()) {
            throw new IllegalStateException(
                    "Product name is missing"
            );
        }

        if (variant.name() == null ||
                variant.name().isBlank()) {
            throw new IllegalStateException(
                    "Product variant name is missing"
            );
        }

        if (variant.price() == null ||
                variant.price().signum() <= 0) {
            throw new IllegalStateException(
                    "Invalid product variant price"
            );
        }

        if (variant.active() == null) {
            throw new IllegalStateException(
                    "Product variant active status is missing"
            );
        }

        if (!variant.active()) {
            throw new IllegalArgumentException(
                    "Product variant is inactive"
            );
        }
    }
    public ProductVariantResponse getValidatedProductVariant(
            Long branchId,
            Long productId,
            Long variantId,
            String staffJwt
    ) {

        validateBranchProductRequest(
                branchId,
                productId,
                staffJwt
        );

        validateProductVariantRequest(
                variantId,
                staffJwt
        );

        ProductResponse product =
                getProductById(
                        productId,
                        staffJwt
                );

        BranchProductResponse branchProduct =
                getBranchProduct(
                        branchId,
                        productId,
                        staffJwt
                );

        ProductVariantResponse variant =
                getProductVariantById(
                        variantId,
                        staffJwt
                );

        validateProductRelationship(
                product,
                branchProduct,
                variant
        );

        return variant;
    }


    private void validateProductRelationship(
            ProductResponse product,
            BranchProductResponse branchProduct,
            ProductVariantResponse variant
    ) {

        if (!product.productCode().equals(
                branchProduct.productCode()
        )) {
            throw new IllegalStateException(
                    "Branch product does not match the requested product"
            );
        }

        if (!product.productCode().equals(
                variant.productCode()
        )) {
            throw new IllegalArgumentException(
                    "Selected variant does not belong to the requested product"
            );
        }
    }
}