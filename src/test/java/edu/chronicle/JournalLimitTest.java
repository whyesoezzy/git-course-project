package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JournalLimitTest {
    @TempDir Path directory;

    @Test
    void returnsLastEntriesInFileOrderWithoutChangingFile() throws IOException {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("Первая", "Вторая", "Третья"));
        byte[] before = Files.readAllBytes(file);
        Journal journal = new Journal(file, Clock.systemUTC());

        assertEquals(List.of("Вторая", "Третья"), journal.list(2));
        assertArrayEquals(before, Files.readAllBytes(file));
    }

    @Test
    void largeLimitReturnsAllActiveEntriesButNoArchive() throws IOException {
        Path file = directory.resolve("journal.txt");
        Files.write(directory.resolve("journal.txt.1"), List.of("Архив"));
        List<String> entries = List.of("Первая", "Вторая", "Третья");
        Files.write(file, entries);

        assertEquals(entries, new Journal(file, Clock.systemUTC()).list(5));
    }

    @Test
    void emptyJournalReturnsEmptyList() throws IOException {
        Path file = Files.createFile(directory.resolve("journal.txt"));
        assertTrue(new Journal(file, Clock.systemUTC()).list(2).isEmpty());
    }

    @Test
    void missingJournalIsNotCreated() throws IOException {
        Path file = directory.resolve("missing.txt");
        assertTrue(new Journal(file, Clock.systemUTC()).list(2).isEmpty());
        assertFalse(Files.exists(file));
    }

    @Test
    void rejectsNonPositiveLimits() {
        Journal journal = new Journal(directory.resolve("journal.txt"), Clock.systemUTC());
        assertThrows(IllegalArgumentException.class, () -> journal.list(0));
        assertThrows(IllegalArgumentException.class, () -> journal.list(-1));
    }

    @Test
    void cliRejectsMissingAndNonNumericLimits() {
        assertThrows(IllegalArgumentException.class,
                () -> ChronicleCli.run(new String[]{"list", "--limit"}));
        assertThrows(IllegalArgumentException.class,
                () -> ChronicleCli.run(new String[]{"list", "--limit", "abc"}));
    }
}
