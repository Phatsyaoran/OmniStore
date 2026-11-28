package com.omnistore.dto;

import java.util.List;

public record AttributeFacetDto(
        String key,
        List<String> values
) {}
