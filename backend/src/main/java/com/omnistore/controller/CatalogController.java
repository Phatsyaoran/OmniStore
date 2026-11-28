package com.omnistore.controller;

import com.omnistore.dto.AttributeFacetDto;
import com.omnistore.dto.CategoryDto;
import com.omnistore.dto.ProductDto;
import com.omnistore.service.CatalogService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    public List<CategoryDto> getCategories() {
        return catalogService.getCategories();
    }

    @GetMapping("/products")
    public List<ProductDto> getProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String categorySlug,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) String sort,
            @RequestParam Map<String, String> allParams
    ) {
        // Extract dynamic JSONB attribute filters passed as attr.<key>=<value>
        Map<String, String> attributeFilters = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("attr.") && entry.getValue() != null && !entry.getValue().isBlank()) {
                String attrName = entry.getKey().substring("attr.".length());
                if (!attrName.isBlank()) {
                    attributeFilters.put(attrName, entry.getValue());
                }
            }
        }
        return catalogService.searchProducts(q, categoryId, categorySlug, featured, attributeFilters, sort);
    }

    @GetMapping("/products/{id}")
    public ProductDto getProductById(@PathVariable Long id) {
        return catalogService.getProductById(id);
    }

    @GetMapping("/products/facets")
    public List<AttributeFacetDto> getAttributeFacets() {
        return catalogService.getAttributeFacets();
    }
}
