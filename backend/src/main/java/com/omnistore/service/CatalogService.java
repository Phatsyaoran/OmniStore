package com.omnistore.service;

import com.omnistore.config.CacheConfig;
import com.omnistore.dto.AttributeFacetDto;
import com.omnistore.dto.CategoryDto;
import com.omnistore.dto.ProductDto;
import com.omnistore.model.Category;
import com.omnistore.model.Product;
import com.omnistore.repository.CategoryRepository;
import com.omnistore.repository.ProductRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CatalogService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CatalogService(CategoryRepository categoryRepository,
                          ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Cacheable(value = CacheConfig.CACHE_CATEGORIES, key = "'all'")
    @Transactional(readOnly = true)
    public List<CategoryDto> getCategories() {
        List<Category> categories = categoryRepository.findByIsActiveTrueOrderByDisplayOrderAscIdAsc();
        List<Product> products = productRepository.findAllActiveWithCategory();

        Map<Long, Long> countByCategory = products.stream()
                .collect(Collectors.groupingBy(p -> p.getCategory().getId(), Collectors.counting()));

        return categories.stream()
                .map(c -> new CategoryDto(
                        c.getId(),
                        c.getName(),
                        c.getSlug(),
                        c.getDescription(),
                        c.getIcon(),
                        c.getDisplayOrder(),
                        c.getAttributeSchema(),
                        c.getIsActive(),
                        countByCategory.getOrDefault(c.getId(), 0L)
                ))
                .toList();
    }

    @Cacheable(value = CacheConfig.CACHE_PRODUCTS, key = "'all'")
    @Transactional(readOnly = true)
    public List<ProductDto> getAllActiveProductsCached() {
        return productRepository.findAllActiveWithCategory().stream()
                .map(CatalogService::toProductDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDto> searchProducts(
            String query,
            Long categoryId,
            String categorySlug,
            Boolean featured,
            Map<String, String> attributeFilters,
            String sort
    ) {
        List<ProductDto> all = getAllActiveProductsCached();
        String normalizedQuery = query == null ? "" : normalize(query);

        List<ProductDto> filtered = all.stream()
                .filter(p -> categoryId == null || Objects.equals(p.categoryId(), categoryId))
                .filter(p -> categorySlug == null || categorySlug.isBlank()
                        || categorySlug.equalsIgnoreCase(p.categorySlug()))
                .filter(p -> featured == null || Objects.equals(p.isFeatured(), featured))
                .filter(p -> normalizedQuery.isEmpty() || matchesQuery(p, normalizedQuery))
                .filter(p -> matchesAttributes(p, attributeFilters))
                .collect(Collectors.toCollection(ArrayList::new));

        if (sort != null) {
            switch (sort.toLowerCase(Locale.ROOT)) {
                case "price_asc" -> filtered.sort(Comparator.comparing(ProductDto::price));
                case "price_desc" -> filtered.sort(Comparator.comparing(ProductDto::price).reversed());
                case "name_asc" -> filtered.sort(Comparator.comparing(ProductDto::name, String.CASE_INSENSITIVE_ORDER));
                default -> { /* keep featured + id order */ }
            }
        }
        return filtered;
    }

    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findActiveByIdWithCategory(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy sản phẩm với ID: " + id));
        return toProductDto(product);
    }

    @Cacheable(value = CacheConfig.CACHE_FACETS, key = "'all'")
    @Transactional(readOnly = true)
    public List<AttributeFacetDto> getAttributeFacets() {
        List<ProductDto> products = getAllActiveProductsCached();
        Map<String, LinkedHashSet<String>> facetMap = new LinkedHashMap<>();

        for (ProductDto product : products) {
            if (product.attributes() == null) continue;
            for (Map.Entry<String, Object> entry : product.attributes().entrySet()) {
                String key = entry.getKey();
                Object val = entry.getValue();
                if (val == null) continue;

                LinkedHashSet<String> bucket = facetMap.computeIfAbsent(key, k -> new LinkedHashSet<>());
                if (val instanceof Collection<?> col) {
                    for (Object item : col) {
                        if (item != null && !item.toString().isBlank()) {
                            bucket.add(item.toString().trim());
                        }
                    }
                } else {
                    String str = val.toString().trim();
                    if (!str.isBlank()) {
                        bucket.add(str);
                    }
                }
            }
        }

        return facetMap.entrySet().stream()
                .filter(e -> !e.getValue().isEmpty() && e.getValue().size() <= 12)
                .map(e -> new AttributeFacetDto(e.getKey(), new ArrayList<>(e.getValue())))
                .toList();
    }

    private boolean matchesQuery(ProductDto p, String normalizedQuery) {
        if (normalize(p.name()).contains(normalizedQuery)) return true;
        if (p.description() != null && normalize(p.description()).contains(normalizedQuery)) return true;
        if (p.categoryName() != null && normalize(p.categoryName()).contains(normalizedQuery)) return true;
        if (p.attributes() != null) {
            for (Object val : p.attributes().values()) {
                if (val != null && normalize(val.toString()).contains(normalizedQuery)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean matchesAttributes(ProductDto p, Map<String, String> filters) {
        if (filters == null || filters.isEmpty()) return true;
        Map<String, Object> attrs = p.attributes();
        if (attrs == null || attrs.isEmpty()) return false;

        for (Map.Entry<String, String> filter : filters.entrySet()) {
            String filterKey = filter.getKey();
            String expectedVal = filter.getValue();
            if (expectedVal == null || expectedVal.isBlank()) continue;

            Object actualVal = attrs.get(filterKey);
            if (actualVal == null) return false;

            if (actualVal instanceof Collection<?> col) {
                boolean anyMatch = col.stream()
                        .filter(Objects::nonNull)
                        .anyMatch(item -> item.toString().trim().equalsIgnoreCase(expectedVal.trim()));
                if (!anyMatch) return false;
            } else {
                if (!actualVal.toString().trim().equalsIgnoreCase(expectedVal.trim())) {
                    return false;
                }
            }
        }
        return true;
    }

    private String normalize(String input) {
        if (input == null) return "";
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'd')
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    public static ProductDto toProductDto(Product p) {
        return new ProductDto(
                p.getId(),
                p.getCategory().getId(),
                p.getCategory().getName(),
                p.getCategory().getSlug(),
                p.getName(),
                p.getSlug(),
                p.getDescription(),
                p.getPrice(),
                p.getOriginalPrice(),
                p.getCurrency(),
                p.getThumbnailUrl(),
                p.getGallery(),
                p.getAttributes(),
                p.getStockQuantity(),
                p.getIsFeatured()
        );
    }
}
