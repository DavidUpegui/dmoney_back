package com.dmoney.dmoney.tracker.domain.category.model;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArchiveStateTest {

    @Test
    void cat24_archives_once_and_restores(){
        ArchiveState state = new ArchiveState();
        OffsetDateTime first = OffsetDateTime.parse("2026-12-08T10:15:30Z");

        assertFalse(state.isArchived());
        assertNull(state.value());

        state.archive(first);
        state.archive(OffsetDateTime.parse("2026-12-09T10:15:30Z"));

        assertTrue(state.isArchived());
        assertEquals(first, state.value());

        state.unarchive();

        assertFalse(state.isArchived());
        assertNull(state.value());
    }

    @Test
    void cat24_rehydrates_an_archived_state(){
        OffsetDateTime archivedAt = OffsetDateTime.parse("2026-12-08T10:15:30Z");

        ArchiveState state = new ArchiveState(archivedAt);

        assertTrue(state.isArchived());
        assertEquals(archivedAt, state.value());
    }
}
