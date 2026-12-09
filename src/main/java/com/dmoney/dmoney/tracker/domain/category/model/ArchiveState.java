package com.dmoney.dmoney.tracker.domain.category.model;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Shared archived/active state for categories and subcategories.
 */
public final class ArchiveState {

    private OffsetDateTime archivedAt;

    public ArchiveState() {
        this(null);
    }

    public ArchiveState(OffsetDateTime archivedAt) {
        this.archivedAt = archivedAt;
    }

    public void archive(OffsetDateTime at) {
        if (archivedAt == null) {
            archivedAt = Objects.requireNonNull(at);
        }
    }

    public void unarchive() {
        archivedAt = null;
    }

    public boolean isArchived() {
        return archivedAt != null;
    }

    public OffsetDateTime value() {
        return archivedAt;
    }
}
