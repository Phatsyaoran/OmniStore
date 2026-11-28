package com.omnistore.dto;

import com.omnistore.model.ContactInfo;
import com.omnistore.model.HeroBanner;
import com.omnistore.model.ThemeConfig;

import java.time.OffsetDateTime;
import java.util.List;

public record StoreConfigDto(
        Long id,
        String configKey,
        String shopName,
        String slogan,
        String logoUrl,
        String activePreset,
        ThemeConfig themeConfig,
        List<HeroBanner> heroBanners,
        ContactInfo contactInfo,
        OffsetDateTime updatedAt
) {}
