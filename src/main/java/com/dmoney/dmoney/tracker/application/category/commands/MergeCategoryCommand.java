package com.dmoney.dmoney.tracker.application.category.commands;

public record MergeCategoryCommand(
        String sourceCategoryId,
        String targetCategoryId,
        String targetSubcategoryId
) {
}
