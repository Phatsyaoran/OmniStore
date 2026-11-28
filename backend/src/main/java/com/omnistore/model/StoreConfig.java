package com.omnistore.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "store_configs")
public class StoreConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_key", nullable = false, unique = true, length = 64)
    private String configKey = "default";

    @Column(name = "shop_name", nullable = false, length = 160)
    private String shopName;

    @Column(name = "slogan", length = 255)
    private String slogan;

    @Column(name = "logo_url", columnDefinition = "TEXT")
    private String logoUrl;

    @Column(name = "active_preset", nullable = false, length = 32)
    private String activePreset = "FASHION";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "theme_config", nullable = false, columnDefinition = "jsonb")
    private ThemeConfig themeConfig = new ThemeConfig();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "hero_banners", nullable = false, columnDefinition = "jsonb")
    private List<HeroBanner> heroBanners = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "contact_info", nullable = false, columnDefinition = "jsonb")
    private ContactInfo contactInfo = new ContactInfo();

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getConfigKey() { return configKey; }
    public void setConfigKey(String configKey) { this.configKey = configKey; }

    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }

    public String getSlogan() { return slogan; }
    public void setSlogan(String slogan) { this.slogan = slogan; }

    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }

    public String getActivePreset() { return activePreset; }
    public void setActivePreset(String activePreset) { this.activePreset = activePreset; }

    public ThemeConfig getThemeConfig() { return themeConfig; }
    public void setThemeConfig(ThemeConfig themeConfig) { this.themeConfig = themeConfig; }

    public List<HeroBanner> getHeroBanners() { return heroBanners; }
    public void setHeroBanners(List<HeroBanner> heroBanners) { this.heroBanners = heroBanners; }

    public ContactInfo getContactInfo() { return contactInfo; }
    public void setContactInfo(ContactInfo contactInfo) { this.contactInfo = contactInfo; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
