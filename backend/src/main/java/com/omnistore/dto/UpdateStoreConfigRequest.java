package com.omnistore.dto;

import com.omnistore.model.ContactInfo;
import com.omnistore.model.HeroBanner;
import com.omnistore.model.ThemeConfig;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateStoreConfigRequest(
        @NotBlank(message = "Tên cửa hàng không được để trống")
        @Size(max = 160)
        String shopName,

        @Size(max = 255)
        String slogan,

        String logoUrl,

        @NotNull(message = "Cấu hình giao diện không được để trống")
        ThemeConfig themeConfig,

        List<HeroBanner> heroBanners,

        ContactInfo contactInfo
) {}
