package com.dmoney.dmoney.tracker.application.category.result;

import com.dmoney.dmoney.tracker.domain.category.model.Category;

import java.time.OffsetDateTime;

public record CategoryResult(
        String id,
        String name,
        String description,
        String type,
        String icon,
        String color,
        OffsetDateTime archivedAt
) {

    public CategoryResult(
            String id,
            String name,
            String description,
            String type,
            String icon,
            String color
    ) {
        this(id, name, description, type, icon, color, null);
    }

    public static CategoryResult from(Category domain){
        return new CategoryResult(
                domain.id().value().toString(),
                domain.name().value(),
                domain.description().value(),
                domain.categoryType().toString(),
                domain.icon() == null ? null : domain.icon().value(),
                domain.color() == null ? null : domain.color().value(),
                domain.archivedAt()
        );
    }
}
