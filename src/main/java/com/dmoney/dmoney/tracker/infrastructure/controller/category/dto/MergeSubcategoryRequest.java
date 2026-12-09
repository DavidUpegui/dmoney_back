package com.dmoney.dmoney.tracker.infrastructure.controller.category.dto;

import jakarta.validation.constraints.NotBlank;

public record MergeSubcategoryRequest(
        @NotBlank(message = "Target subcategory is required.")
        String targetSubcategoryId
) {
}
