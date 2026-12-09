package com.dmoney.dmoney.tracker.infrastructure.controller.category.dto;

import jakarta.validation.constraints.NotBlank;

public record MergeCategoryRequest(
        @NotBlank(message = "Target category is required.")
        String targetCategoryId,
        @NotBlank(message = "Target subcategory is required.")
        String targetSubcategoryId
) {
}
