package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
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

    @Test void listNIsGreaterThanListSize() throws Exception {
        Path file = directory.resolve("journal.txt");
        int n = 5;
        Files.write(file, List.of("first", "second", "third", "fourth"), StandardCharsets.UTF_8);
        assertEquals(List.of("first", "second", "third", "fourth"), new Journal(file, clock).list(n), String.format("Результат: %s", new Journal(file, clock).list(n).toString()));
    }

    @Test void listNIsLessThanListSize() throws Exception {
        Path file = directory.resolve("journal.txt");
        int n = 2;
        Files.write(file, List.of("first", "second", "third", "fourth"), StandardCharsets.UTF_8);
        assertEquals(List.of("third", "fourth"), new Journal(file, clock).list(n), String.format("Результат: %s", new Journal(file, clock).list(n).toString()));
    }

    @Test void listIsEmptyWithN() throws Exception {
        Path file = directory.resolve("journal.txt");
        int n = 2;
        Files.write(file, List.of(), StandardCharsets.UTF_8);
        assertEquals(List.of(), new Journal(file, clock).list(n), String.format("Результат: %s", new Journal(file, clock).list(n).toString()));
    }

    @Test void listNegativeNThrowsIOException() throws Exception {
        Path file = directory.resolve("journal.txt");
        int n = -2;
        Files.write(file, List.of("first", "second", "third", "fourth"), StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> new Journal(file, clock).list(n));
    }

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
}
