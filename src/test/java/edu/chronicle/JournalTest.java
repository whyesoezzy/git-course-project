package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JournalTest {
    @TempDir Path directory;
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);

    @Test void addPreservesPreviousEntriesAndUtf8() throws Exception {
        Path file = directory.resolve("journal.txt");
        Journal journal = new Journal(file, clock);
        journal.add("Первая запись");
        journal.add("Вторая запись");
        assertEquals(List.of("[2026-01-02T03:04:05Z] Первая запись",
                "[2026-01-02T03:04:05Z] Вторая запись"), Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    @Test void listIncludesFirstLineAndKeepsOrder() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("first", "second"), StandardCharsets.UTF_8);
        assertEquals(List.of("first", "second"), new Journal(file, clock).list());
    }

    @Test void absentJournalIsEmpty() throws Exception {
        assertTrue(new Journal(directory.resolve("missing.txt"), clock).list().isEmpty());
    }

    @Test void rejectsBlankAndMultilineEntriesWithoutChangingFile() throws Exception {
        Path file = directory.resolve("journal.txt");
        Journal journal = new Journal(file, clock);
        journal.add("original");
        byte[] before = Files.readAllBytes(file);
        for (String invalid : List.of("", "  ", "one\ntwo", "one\rtwo")) {
            assertThrows(IllegalArgumentException.class, () -> journal.add(invalid));
        }
        assertArrayEquals(before, Files.readAllBytes(file));
    }

    @Test void ioErrorIsReportedToCaller() throws Exception {
        Journal journal = new Journal(directory.resolve("absent-parent").resolve("journal.txt"), clock);
        assertThrows(java.io.IOException.class, () -> journal.add("text"));
    }

    @Test void listLimitReturnsLastNEntriesInFileOrder() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("Первая", "Вторая", "Третья"), StandardCharsets.UTF_8);
        assertEquals(List.of("Вторая", "Третья"), new Journal(file, clock).list(2));
    }

    @Test void listLimitLargerThanEntriesReturnsAll() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("Первая", "Вторая", "Третья"), StandardCharsets.UTF_8);
        assertEquals(List.of("Первая", "Вторая", "Третья"), new Journal(file, clock).list(5));
    }

    @Test void listLimitEmptyOrMissingJournalIsEmpty() throws Exception {
        Path missing = directory.resolve("missing.txt");
        assertTrue(new Journal(missing, clock).list(2).isEmpty());
        assertFalse(Files.exists(missing));

        Path empty = directory.resolve("empty.txt");
        Files.write(empty, List.of(), StandardCharsets.UTF_8);
        assertTrue(new Journal(empty, clock).list(2).isEmpty());
    }

    @Test void listLimitRejectsNonPositiveValue() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("Первая"), StandardCharsets.UTF_8);
        Journal journal = new Journal(file, clock);
        assertThrows(IllegalArgumentException.class, () -> journal.list(0));
        assertThrows(IllegalArgumentException.class, () -> journal.list(-1));
    }
}
