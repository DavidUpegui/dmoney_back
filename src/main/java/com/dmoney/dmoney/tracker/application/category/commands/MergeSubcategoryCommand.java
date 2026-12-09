package com.dmoney.dmoney.tracker.application.category.commands;

public record MergeSubcategoryCommand(
        String categoryId,
        String sourceSubcategoryId,
        String targetSubcategoryId
) {
}
