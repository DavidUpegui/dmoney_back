package com.dmoney.dmoney.tracker.application.category.result;

import com.dmoney.dmoney.tracker.domain.category.model.Subcategory;

import java.time.OffsetDateTime;

public record SubcategoryResult(
        String categoryId,
        String subcategoryId,
        String subcategoryName,
        String subcategoryDescription,
        String icon,
        String color,
        OffsetDateTime archivedAt
) {

    public SubcategoryResult(
            String categoryId,
            String subcategoryId,
            String subcategoryName,
            String subcategoryDescription,
            String icon,
            String color
    ) {
        this(categoryId, subcategoryId, subcategoryName, subcategoryDescription, icon, color, null);
    }

    public static SubcategoryResult from(Subcategory subcategoryDomain, String categoryId){
        return new SubcategoryResult(
                categoryId,
                subcategoryDomain.id().value().toString(),
                subcategoryDomain.name().value(),
                subcategoryDomain.description().value(),
                subcategoryDomain.icon() == null ? null : subcategoryDomain.icon().value(),
                subcategoryDomain.color() == null ? null : subcategoryDomain.color().value(),
                subcategoryDomain.archivedAt()
        );
    }
}
