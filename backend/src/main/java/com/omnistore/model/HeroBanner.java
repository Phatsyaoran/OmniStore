package com.omnistore.model;

import java.io.Serializable;

public class HeroBanner implements Serializable {
    private String badge;
    private String title;
    private String subtitle;
    private String imageUrl;
    private String ctaText;
    private String ctaLink;

    public HeroBanner() {}

    public HeroBanner(String badge, String title, String subtitle,
                      String imageUrl, String ctaText, String ctaLink) {
        this.badge = badge;
        this.title = title;
        this.subtitle = subtitle;
        this.imageUrl = imageUrl;
        this.ctaText = ctaText;
        this.ctaLink = ctaLink;
    }

    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getCtaText() { return ctaText; }
    public void setCtaText(String ctaText) { this.ctaText = ctaText; }

    public String getCtaLink() { return ctaLink; }
    public void setCtaLink(String ctaLink) { this.ctaLink = ctaLink; }
}
