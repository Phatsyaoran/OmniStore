package com.omnistore.service;

import com.omnistore.config.CacheConfig;
import com.omnistore.dto.StoreConfigDto;
import com.omnistore.dto.UpdateStoreConfigRequest;
import com.omnistore.model.ContactInfo;
import com.omnistore.model.StoreConfig;
import com.omnistore.repository.StoreConfigRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
public class StoreConfigService {

    public static final String DEFAULT_CONFIG_KEY = "default";

    private final StoreConfigRepository storeConfigRepository;

    public StoreConfigService(StoreConfigRepository storeConfigRepository) {
        this.storeConfigRepository = storeConfigRepository;
    }

    @Cacheable(value = CacheConfig.CACHE_STORE_CONFIG, key = "'default'")
    @Transactional(readOnly = true)
    public StoreConfigDto getActiveConfig() {
        StoreConfig config = storeConfigRepository.findByConfigKey(DEFAULT_CONFIG_KEY)
                .orElseThrow(() -> new IllegalStateException("Chưa có cấu hình cửa hàng trong cơ sở dữ liệu"));
        return toDto(config);
    }

    @CacheEvict(value = CacheConfig.CACHE_STORE_CONFIG, allEntries = true)
    @Transactional
    public StoreConfigDto updateConfig(UpdateStoreConfigRequest request) {
        StoreConfig config = storeConfigRepository.findByConfigKey(DEFAULT_CONFIG_KEY)
                .orElseGet(() -> {
                    StoreConfig fresh = new StoreConfig();
                    fresh.setConfigKey(DEFAULT_CONFIG_KEY);
                    return fresh;
                });

        config.setShopName(request.shopName().trim());
        config.setSlogan(request.slogan() != null ? request.slogan().trim() : "");
        config.setLogoUrl(request.logoUrl() != null ? request.logoUrl().trim() : "");
        config.setThemeConfig(request.themeConfig());

        if (request.heroBanners() != null) {
            config.setHeroBanners(new ArrayList<>(request.heroBanners()));
        }
        if (request.contactInfo() != null) {
            config.setContactInfo(request.contactInfo());
        } else if (config.getContactInfo() == null) {
            config.setContactInfo(new ContactInfo());
        }

        StoreConfig saved = storeConfigRepository.save(config);
        return toDto(saved);
    }

    public static StoreConfigDto toDto(StoreConfig config) {
        return new StoreConfigDto(
                config.getId(),
                config.getConfigKey(),
                config.getShopName(),
                config.getSlogan(),
                config.getLogoUrl(),
                config.getActivePreset(),
                config.getThemeConfig(),
                config.getHeroBanners(),
                config.getContactInfo(),
                config.getUpdatedAt()
        );
    }
}
