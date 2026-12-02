package com.skillloop.catalog.dto;

import java.util.List;
import java.util.Map;

public record SearchResponse(
        long total,
        int page,
        int size,
        List<SearchItem> results,
        Map<String, Map<String, Long>> facets
) {
}
