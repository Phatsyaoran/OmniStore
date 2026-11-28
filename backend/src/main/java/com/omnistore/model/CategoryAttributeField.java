package com.omnistore.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CategoryAttributeField implements Serializable {
    private String name;            // e.g. "Kích cỡ", "Màu sắc", "RAM", "Bảo hành"
    private String inputType;       // "multi" (array of selectable options) | "text" (single value)
    private String placeholder;     // helper hint for admin form
    private List<String> options = new ArrayList<>(); // suggested/default options

    public CategoryAttributeField() {}

    public CategoryAttributeField(String name, String inputType, String placeholder, List<String> options) {
        this.name = name;
        this.inputType = inputType;
        this.placeholder = placeholder;
        this.options = options != null ? new ArrayList<>(options) : new ArrayList<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInputType() { return inputType; }
    public void setInputType(String inputType) { this.inputType = inputType; }

    public String getPlaceholder() { return placeholder; }
    public void setPlaceholder(String placeholder) { this.placeholder = placeholder; }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) {
        this.options = options != null ? new ArrayList<>(options) : new ArrayList<>();
    }
}
