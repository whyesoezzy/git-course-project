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

class JournalLimitTest {
    @TempDir Path directory;
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);

    @Test void listWithLimitReturnsLastNEntriesInOrder() throws Exception {
        Path file = directory.resolve("limit-journal.txt");
        Journal journal = new Journal(file, clock);
        journal.add("Первая");
        journal.add("Вторая");
        journal.add("Третья");

        assertEquals(
                List.of(
                        "[2026-01-02T03:04:05Z] Вторая",
                        "[2026-01-02T03:04:05Z] Третья"),
                journal.list(2));
    }

    @Test void listWithLimitGreaterThanCountReturnsAllEntries() throws Exception {
        Path file = directory.resolve("limit-overflow.txt");
        Journal journal = new Journal(file, clock);
        journal.add("Первая");
        journal.add("Вторая");
        journal.add("Третья");

        assertEquals(
                List.of(
                        "[2026-01-02T03:04:05Z] Первая",
                        "[2026-01-02T03:04:05Z] Вторая",
                        "[2026-01-02T03:04:05Z] Третья"),
                journal.list(5));
    }

    @Test void listWithLimitOnMissingOrEmptyJournalReturnsEmptyWithoutSideEffects() throws Exception {
        Path missing = directory.resolve("missing.txt");
        assertTrue(new Journal(missing, clock).list(3).isEmpty());
        assertFalse(Files.exists(missing));

        Path empty = directory.resolve("empty.txt");
        Files.createFile(empty);
        assertTrue(new Journal(empty, clock).list(3).isEmpty());
        assertEquals(0L, Files.size(empty));
    }

    @Test void listWithLimitDoesNotReadRotationArchive() throws Exception {
        Path file = directory.resolve("rotated.txt");
        Journal journal = new Journal(file, clock, 40);
        journal.add("Первая");
        journal.add("Вторая");

        assertEquals(List.of("[2026-01-02T03:04:05Z] Вторая"), journal.list(5));
    }

    @Test void rejectsNonPositiveAndInvalidLimitValues() throws Exception {
        Path file = directory.resolve("invalid-limit.txt");
        Journal journal = new Journal(file, clock);
        assertThrows(IllegalArgumentException.class, () -> journal.list(0));
        assertThrows(IllegalArgumentException.class, () -> journal.list(-1));

        String previous = System.getProperty("chronicle.file");
        System.setProperty("chronicle.file", file.toString());
        try {
            assertThrows(IllegalArgumentException.class, () -> ChronicleCli.run(new String[]{"list", "--limit"}));
            assertThrows(IllegalArgumentException.class, () -> ChronicleCli.run(new String[]{"list", "--limit", "0"}));
            assertThrows(IllegalArgumentException.class, () -> ChronicleCli.run(new String[]{"list", "--limit", "-3"}));
            assertThrows(IllegalArgumentException.class, () -> ChronicleCli.run(new String[]{"list", "--limit", "abc"}));
        } finally {
            if (previous == null) {
                System.clearProperty("chronicle.file");
            } else {
                System.setProperty("chronicle.file", previous);
            }
        }
    }
}