package com.omnistore.repository;

import com.omnistore.model.StoreConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoreConfigRepository extends JpaRepository<StoreConfig, Long> {
    Optional<StoreConfig> findByConfigKey(String configKey);
}
