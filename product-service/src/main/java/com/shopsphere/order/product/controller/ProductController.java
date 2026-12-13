package com.shopsphere.order.product.controller;


import com.shopsphere.order.product.dto.PageResponse;
import com.shopsphere.order.product.dto.ProductRequest;
import com.shopsphere.order.product.dto.ProductResponse;
import com.shopsphere.order.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

/*    @GetMapping
    public List<ProductResponse> list() {
        return productService.list();
    }*/

    @GetMapping
    public PageResponse<ProductResponse> search(@RequestParam(required = false) String name,
                                                @PageableDefault(size = 10,sort = "id")Pageable pageable){
        return productService.search(name, pageable);
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productService.deactivate(id);
    }
}
