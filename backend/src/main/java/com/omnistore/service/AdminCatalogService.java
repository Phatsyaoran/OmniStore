package com.omnistore.service;

import com.omnistore.config.CacheConfig;
import com.omnistore.dto.CategoryDto;
import com.omnistore.dto.ProductDto;
import com.omnistore.dto.SaveCategoryRequest;
import com.omnistore.dto.SaveProductRequest;
import com.omnistore.model.Category;
import com.omnistore.model.Product;
import com.omnistore.repository.CategoryRepository;
import com.omnistore.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminCatalogService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public AdminCatalogService(CategoryRepository categoryRepository,
                               ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listAllCategories() {
        List<Category> categories = categoryRepository.findAllByOrderByDisplayOrderAscIdAsc();
        List<Product> products = productRepository.findAllWithCategoryOrderByIdDesc();
        Map<Long, Long> counts = products.stream()
                .collect(Collectors.groupingBy(p -> p.getCategory().getId(), Collectors.counting()));

        return categories.stream()
                .map(c -> toCategoryDto(c, counts.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    @CacheEvict(value = {CacheConfig.CACHE_CATEGORIES, CacheConfig.CACHE_PRODUCTS, CacheConfig.CACHE_FACETS}, allEntries = true)
    @Transactional
    public CategoryDto createCategory(SaveCategoryRequest request) {
        Category category = new Category();
        applyCategoryRequest(category, request, true);
        Category saved = categoryRepository.save(category);
        return toCategoryDto(saved, 0L);
    }

    @CacheEvict(value = {CacheConfig.CACHE_CATEGORIES, CacheConfig.CACHE_PRODUCTS, CacheConfig.CACHE_FACETS}, allEntries = true)
    @Transactional
    public CategoryDto updateCategory(Long id, SaveCategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy danh mục #" + id));
        applyCategoryRequest(category, request, false);
        Category saved = categoryRepository.save(category);
        long count = productRepository.countByCategoryId(saved.getId());
        return toCategoryDto(saved, count);
    }

    @CacheEvict(value = {CacheConfig.CACHE_CATEGORIES, CacheConfig.CACHE_PRODUCTS, CacheConfig.CACHE_FACETS}, allEntries = true)
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy danh mục #" + id));
        long productCount = productRepository.countByCategoryId(id);
        if (productCount > 0) {
            throw new IllegalArgumentException(
                    "Không thể xóa danh mục \"" + category.getName() + "\" vì đang có " + productCount + " sản phẩm. Hãy chuyển hoặc xóa sản phẩm trước.");
        }
        categoryRepository.delete(category);
    }

    @Transactional(readOnly = true)
    public List<ProductDto> listAllProducts() {
        return productRepository.findAllWithCategoryOrderByIdDesc().stream()
                .map(CatalogService::toProductDto)
                .toList();
    }

    @CacheEvict(value = {CacheConfig.CACHE_CATEGORIES, CacheConfig.CACHE_PRODUCTS, CacheConfig.CACHE_FACETS}, allEntries = true)
    @Transactional
    public ProductDto createProduct(SaveProductRequest request) {
        Product product = new Product();
        applyProductRequest(product, request, true);
        Product saved = productRepository.save(product);
        return CatalogService.toProductDto(saved);
    }

    @CacheEvict(value = {CacheConfig.CACHE_CATEGORIES, CacheConfig.CACHE_PRODUCTS, CacheConfig.CACHE_FACETS}, allEntries = true)
    @Transactional
    public ProductDto updateProduct(Long id, SaveProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy sản phẩm #" + id));
        applyProductRequest(product, request, false);
        Product saved = productRepository.save(product);
        return CatalogService.toProductDto(saved);
    }

    @CacheEvict(value = {CacheConfig.CACHE_CATEGORIES, CacheConfig.CACHE_PRODUCTS, CacheConfig.CACHE_FACETS}, allEntries = true)
    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new NoSuchElementException("Không tìm thấy sản phẩm #" + id);
        }
        productRepository.deleteById(id);
    }

    private void applyCategoryRequest(Category category, SaveCategoryRequest request, boolean isNew) {
        category.setName(request.name().trim());
        String baseSlug = (request.slug() != null && !request.slug().isBlank())
                ? slugify(request.slug())
                : slugify(request.name());
        if (isNew || !baseSlug.equals(category.getSlug())) {
            category.setSlug(ensureUniqueCategorySlug(baseSlug, category.getId()));
        }
        category.setDescription(request.description() != null ? request.description().trim() : "");
        category.setIcon(request.icon() != null ? request.icon().trim() : "📦");
        category.setDisplayOrder(request.displayOrder() != null ? request.displayOrder() : 0);
        category.setAttributeSchema(request.attributeSchema() != null ? request.attributeSchema() : List.of());
        category.setIsActive(request.isActive() != null ? request.isActive() : true);
    }

    private void applyProductRequest(Product product, SaveProductRequest request, boolean isNew) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NoSuchElementException("Danh mục không tồn tại (ID: " + request.categoryId() + ")"));

        product.setCategory(category);
        product.setName(request.name().trim());
        String baseSlug = (request.slug() != null && !request.slug().isBlank())
                ? slugify(request.slug())
                : slugify(request.name());
        if (isNew || !baseSlug.equals(product.getSlug())) {
            product.setSlug(ensureUniqueProductSlug(baseSlug, product.getId()));
        }
        product.setDescription(request.description() != null ? request.description().trim() : "");
        product.setPrice(request.price());
        product.setOriginalPrice(request.originalPrice());
        product.setCurrency(request.currency() != null && !request.currency().isBlank() ? request.currency().trim() : "VND");
        product.setThumbnailUrl(request.thumbnailUrl() != null ? request.thumbnailUrl().trim() : "");

        List<String> gallery = request.gallery() != null && !request.gallery().isEmpty()
                ? request.gallery().stream().filter(Objects::nonNull).map(String::trim).filter(s -> !s.isBlank()).toList()
                : (product.getThumbnailUrl() != null && !product.getThumbnailUrl().isBlank()
                    ? List.of(product.getThumbnailUrl())
                    : List.of());
        product.setGallery(new ArrayList<>(gallery));

        Map<String, Object> cleanAttrs = new LinkedHashMap<>();
        if (request.attributes() != null) {
            request.attributes().forEach((k, v) -> {
                if (k != null && !k.isBlank() && v != null) {
                    if (v instanceof Collection<?> col) {
                        List<String> items = col.stream()
                                .filter(Objects::nonNull)
                                .map(Object::toString)
                                .map(String::trim)
                                .filter(s -> !s.isBlank())
                                .toList();
                        if (!items.isEmpty()) cleanAttrs.put(k.trim(), items);
                    } else if (!v.toString().isBlank()) {
                        cleanAttrs.put(k.trim(), v.toString().trim());
                    }
                }
            });
        }
        product.setAttributes(cleanAttrs);
        product.setStockQuantity(request.stockQuantity());
        product.setIsFeatured(request.isFeatured() != null ? request.isFeatured() : false);
        product.setIsActive(request.isActive() != null ? request.isActive() : true);
    }

    private String ensureUniqueCategorySlug(String baseSlug, Long currentId) {
        String candidate = baseSlug.isBlank() ? "danh-muc" : baseSlug;
        int suffix = 2;
        while (categoryRepository.findBySlug(candidate)
                .filter(existing -> !Objects.equals(existing.getId(), currentId))
                .isPresent()) {
            candidate = baseSlug + "-" + suffix++;
        }
        return candidate;
    }

    private String ensureUniqueProductSlug(String baseSlug, Long currentId) {
        String candidate = baseSlug.isBlank() ? "san-pham" : baseSlug;
        int suffix = 2;
        while (productRepository.existsBySlug(candidate)) {
            candidate = baseSlug + "-" + suffix++;
        }
        return candidate;
    }

    private String slugify(String input) {
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'd')
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }

    private CategoryDto toCategoryDto(Category c, long count) {
        return new CategoryDto(
                c.getId(),
                c.getName(),
                c.getSlug(),
                c.getDescription(),
                c.getIcon(),
                c.getDisplayOrder(),
                c.getAttributeSchema(),
                c.getIsActive(),
                count
        );
    }
}
