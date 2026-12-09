package com.dmoney.dmoney.tracker.application.category.result;

public record MergeCategoryResult(
        int movedMovements,
        int deletedSubcategories
) {
}
