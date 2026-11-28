package com.omnistore.model;

import java.io.Serializable;

public class ThemeConfig implements Serializable {
    private String themePreset;      // minimal | tech-dark | streetwear | pastel
    private String primaryColor;     // hex e.g. #111827
    private String accentColor;      // hex e.g. #e11d48
    private String backgroundColor;  // hex
    private String surfaceColor;     // hex
    private String textColor;        // hex
    private String fontFamily;       // e.g. Be Vietnam Pro, Space Grotesk, Quicksand, Playfair Display
    private Integer borderRadius;    // px: 0 - 28
    private String layoutStyle;      // grid | editorial | compact

    public ThemeConfig() {}

    public ThemeConfig(String themePreset, String primaryColor, String accentColor,
                       String backgroundColor, String surfaceColor, String textColor,
                       String fontFamily, Integer borderRadius, String layoutStyle) {
        this.themePreset = themePreset;
        this.primaryColor = primaryColor;
        this.accentColor = accentColor;
        this.backgroundColor = backgroundColor;
        this.surfaceColor = surfaceColor;
        this.textColor = textColor;
        this.fontFamily = fontFamily;
        this.borderRadius = borderRadius;
        this.layoutStyle = layoutStyle;
    }

    public String getThemePreset() { return themePreset; }
    public void setThemePreset(String themePreset) { this.themePreset = themePreset; }

    public String getPrimaryColor() { return primaryColor; }
    public void setPrimaryColor(String primaryColor) { this.primaryColor = primaryColor; }

    public String getAccentColor() { return accentColor; }
    public void setAccentColor(String accentColor) { this.accentColor = accentColor; }

    public String getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(String backgroundColor) { this.backgroundColor = backgroundColor; }

    public String getSurfaceColor() { return surfaceColor; }
    public void setSurfaceColor(String surfaceColor) { this.surfaceColor = surfaceColor; }

    public String getTextColor() { return textColor; }
    public void setTextColor(String textColor) { this.textColor = textColor; }

    public String getFontFamily() { return fontFamily; }
    public void setFontFamily(String fontFamily) { this.fontFamily = fontFamily; }

    public Integer getBorderRadius() { return borderRadius; }
    public void setBorderRadius(Integer borderRadius) { this.borderRadius = borderRadius; }

    public String getLayoutStyle() { return layoutStyle; }
    public void setLayoutStyle(String layoutStyle) { this.layoutStyle = layoutStyle; }
}
