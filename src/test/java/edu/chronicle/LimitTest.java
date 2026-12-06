package edu.chronicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LimitTest {
    @TempDir
    Path dir;

    private Journal journalWithThreeEntries() throws IOException {
        Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);
        Journal journal = new Journal(dir.resolve("limit-test.txt"), clock);
        journal.add("Первая");
        journal.add("Вторая");
        journal.add("Третья");
        return journal;
    }

    @Test
    void returnsLastNEntriesInFileOrder() throws IOException {
        List<String> result = journalWithThreeEntries().list(2);
        assertEquals(2, result.size());
        assertTrue(result.get(0).endsWith("Вторая"));
        assertTrue(result.get(1).endsWith("Третья"));
    }

    @Test
    void limitLargerThanSizeReturnsAllEntries() throws IOException {
        List<String> result = journalWithThreeEntries().list(5);
        assertEquals(3, result.size());
        assertTrue(result.get(0).endsWith("Первая"));
    }

    @Test
    void emptyJournalReturnsEmptyResult() throws IOException {
        Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);
        Journal journal = new Journal(dir.resolve("missing.txt"), clock);
        assertTrue(journal.list(3).isEmpty());
    }

    @Test
    void nonPositiveLimitIsRejected() throws IOException {
        Journal journal = journalWithThreeEntries();
        assertThrows(IllegalArgumentException.class, () -> journal.list(0));
        assertThrows(IllegalArgumentException.class, () -> journal.list(-1));
    }
}
