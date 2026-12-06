package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JournalLimitTest {
    @TempDir
    Path dir;

    private Journal journal() {
        return new Journal(dir.resolve("journal.txt"),
                Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC));
    }

    @Test
    void returnsLastNEntriesInFileOrder() throws Exception {
        Journal j = journal();
        j.add("Первая");
        j.add("Вторая");
        j.add("Третья");
        List<String> result = j.list(2);
        assertEquals(2, result.size());
        assertTrue(result.get(0).endsWith("Вторая"));
        assertTrue(result.get(1).endsWith("Третья"));
    }

    @Test
    void limitGreaterThanSizeReturnsAllEntries() throws Exception {
        Journal j = journal();
        j.add("Первая");
        j.add("Вторая");
        j.add("Третья");
        assertEquals(3, j.list(5).size());
    }

    @Test
    void emptyJournalReturnsEmptyResult() throws Exception {
        assertTrue(journal().list(3).isEmpty());
    }

    @Test
    void nonPositiveLimitIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> journal().list(0));
    }
}