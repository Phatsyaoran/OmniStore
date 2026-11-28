package com.omnistore.repository;

import com.omnistore.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByIsActiveTrueOrderByDisplayOrderAscIdAsc();
    List<Category> findAllByOrderByDisplayOrderAscIdAsc();
    Optional<Category> findBySlug(String slug);
    boolean existsBySlug(String slug);
}
