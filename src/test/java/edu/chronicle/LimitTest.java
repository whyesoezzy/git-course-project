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

class LimitTest {
    @TempDir Path directory;
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);

    @Test void returnsLastEntriesInFileOrder() throws Exception {
        Path file = directory.resolve("journal.txt");
        Journal journal = new Journal(file, clock);
        journal.add("Первая");
        journal.add("Вторая");
        journal.add("Третья");
        assertEquals(List.of("[2026-01-02T03:04:05Z] Вторая",
                "[2026-01-02T03:04:05Z] Третья"), journal.list(2));
    }

    @Test void limitGreaterThanSizeReturnsAllEntries() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("first", "second", "third"), StandardCharsets.UTF_8);
        Journal journal = new Journal(file, clock);
        assertEquals(List.of("first", "second", "third"), journal.list(5));
    }

    @Test void emptyAndMissingJournalReturnEmptyWithoutCreatingFile() throws Exception {
        Path file = directory.resolve("journal.txt");
        Journal journal = new Journal(file, clock);
        assertTrue(journal.list(5).isEmpty());
        assertFalse(Files.exists(file));
        Files.createFile(file);
        assertTrue(journal.list(5).isEmpty());
        assertEquals(0, Files.size(file));
    }

    @Test void rejectsNonpositiveLimit() {
        Journal journal = new Journal(directory.resolve("journal.txt"), clock);
        assertThrows(IllegalArgumentException.class, () -> journal.list(0));
        assertThrows(IllegalArgumentException.class, () -> journal.list(-1));
    }

    @Test void readsOnlyActiveJournalWithoutChangingFiles() throws Exception {
        Path file = directory.resolve("journal.txt");
        Path archive = directory.resolve("journal.txt.1");
        Files.write(file, List.of("first", "second"), StandardCharsets.UTF_8);
        Files.writeString(archive, "archived", StandardCharsets.UTF_8);
        byte[] before = Files.readAllBytes(file);
        byte[] archiveBefore = Files.readAllBytes(archive);
        assertEquals(List.of("first", "second"), new Journal(file, clock).list(5));
        assertArrayEquals(before, Files.readAllBytes(file));
        assertArrayEquals(archiveBefore, Files.readAllBytes(archive));
    }

    @Test void cliRejectsMissingAndInvalidValues() {
        for (String[] args : List.of(new String[]{"list", "--limit"},
                new String[]{"list", "--limit", "abc"},
                new String[]{"list", "--limit", "0"},
                new String[]{"list", "--limit", "-1"})) {
            assertThrows(IllegalArgumentException.class, () -> ChronicleCli.run(args));
        }
    }
}
