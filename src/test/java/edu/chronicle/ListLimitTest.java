package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ListLimitTest {
    @TempDir Path directory;
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);

    @Test void returnsLastNEntriesInFileOrder() throws Exception {
        Journal journal = new Journal(directory.resolve("limit-journal.txt"), clock);
        journal.add("Первая");
        journal.add("Вторая");
        journal.add("Третья");
        assertEquals(List.of("[2026-01-02T03:04:05Z] Вторая", "[2026-01-02T03:04:05Z] Третья"), journal.list(2));
    }

    @Test void limitGreaterThanEntryCountReturnsAllEntries() throws Exception {
        Journal journal = new Journal(directory.resolve("limit-journal.txt"), clock);
        journal.add("Первая");
        journal.add("Вторая");
        journal.add("Третья");
        assertEquals(List.of("[2026-01-02T03:04:05Z] Первая", "[2026-01-02T03:04:05Z] Вторая",
                "[2026-01-02T03:04:05Z] Третья"), journal.list(5));
    }

    @Test void emptyJournalGivesEmptyResult() throws Exception {
        Path empty = directory.resolve("empty.txt");
        Files.write(empty, new byte[0]);
        assertTrue(new Journal(empty, clock).list(3).isEmpty());
    }
}