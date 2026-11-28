package com.omnistore.controller;

import com.omnistore.dto.CategoryDto;
import com.omnistore.dto.ProductDto;
import com.omnistore.dto.SaveCategoryRequest;
import com.omnistore.dto.SaveProductRequest;
import com.omnistore.service.AdminCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminCatalogController {

    private final AdminCatalogService adminCatalogService;

    public AdminCatalogController(AdminCatalogService adminCatalogService) {
        this.adminCatalogService = adminCatalogService;
    }

    @GetMapping("/categories")
    public List<CategoryDto> listCategories() {
        return adminCatalogService.listAllCategories();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDto createCategory(@Valid @RequestBody SaveCategoryRequest request) {
        return adminCatalogService.createCategory(request);
    }

    @PutMapping("/categories/{id}")
    public CategoryDto updateCategory(@PathVariable Long id,
                                      @Valid @RequestBody SaveCategoryRequest request) {
        return adminCatalogService.updateCategory(id, request);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        adminCatalogService.deleteCategory(id);
    }

    @GetMapping("/products")
    public List<ProductDto> listProducts() {
        return adminCatalogService.listAllProducts();
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto createProduct(@Valid @RequestBody SaveProductRequest request) {
        return adminCatalogService.createProduct(request);
    }

    @PutMapping("/products/{id}")
    public ProductDto updateProduct(@PathVariable Long id,
                                    @Valid @RequestBody SaveProductRequest request) {
        return adminCatalogService.updateProduct(id, request);
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        adminCatalogService.deleteProduct(id);
    }
}
