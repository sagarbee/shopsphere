package com.shopsphere.order.product.service;

import com.shopsphere.order.product.dto.PageResponse;
import com.shopsphere.order.product.dto.ProductRequest;
import com.shopsphere.order.product.dto.ProductResponse;
import com.shopsphere.order.product.entity.Product;
import com.shopsphere.order.product.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
@Transactional
public class ProductService {

    public static final String CACHE = "products";

    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public ProductResponse create(ProductRequest request) {
        Product saved = products.save(new Product(request.name(), request.description(), request.price(), request.stockQuantity()));
        return toResponse(saved);
    }

/*    @Transactional(readOnly = true)
    public List<ProductResponse> list() {
        return products.findByActiveTrue().stream().map(this::toResponse).toList();
    }*/

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String name, Pageable pageable){
        Page<Product> page = (name == null || name.isBlank())
                ?products.findByActiveTrue(pageable)
                :products.findByActiveTrueAndNameContainingIgnoreCase(name.trim(), pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Cacheable(cacheNames = CACHE, key = "#id")
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return toResponse(findActive(id));
    }

    @CacheEvict(cacheNames = CACHE, key = "#id")
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findActive(id);
        product.updateDetails(request.name(), request.description(), request.price(), request.stockQuantity());
        return toResponse(product);
    }

    @CacheEvict(cacheNames = CACHE, key = "#id")
    public void deactivate(Long id) {
        findActive(id).deactivate();
    }

    private Product findActive(Long id) {
        return products.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.getStockQuantity(), p.isActive(), p.getCreatedAt());
    }
}

