package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListLimitTest {

    @TempDir
    Path directory;

    private final Clock clock = Clock.systemUTC();

    @Test
    void returnsLastEntriesInOrder() throws Exception {
        Path file = directory.resolve("journal.txt");

        Files.write(file, List.of("Первая", "Вторая", "Третья"),
                StandardCharsets.UTF_8);

        Journal journal = new Journal(file, clock);

        assertEquals(List.of("Вторая", "Третья"), journal.list(2));
    }

    @Test
    void returnsAllEntriesWhenLimitIsGreater() throws Exception {
        Path file = directory.resolve("journal.txt");

        Files.write(file, List.of("Первая", "Вторая"),
                StandardCharsets.UTF_8);

        Journal journal = new Journal(file, clock);

        assertEquals(List.of("Первая", "Вторая"), journal.list(5));
    }

    @Test
    void emptyJournalReturnsEmptyList() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.createFile(file);

        assertTrue(new Journal(file, clock).list(5).isEmpty());
    }

    @Test
    void absentJournalIsNotCreated() throws Exception {
        Path file = directory.resolve("missing.txt");

        assertTrue(new Journal(file, clock).list(5).isEmpty());
        assertFalse(Files.exists(file));
    }

    @Test
    void rejectsInvalidLimitArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> ChronicleCli.run(new String[]{"list", "--limit", "0"}));

        assertThrows(IllegalArgumentException.class,
                () -> ChronicleCli.run(new String[]{"list", "--limit", "-1"}));

        assertThrows(IllegalArgumentException.class,
                () -> ChronicleCli.run(new String[]{"list", "--limit", "abc"}));

        assertThrows(IllegalArgumentException.class,
                () -> ChronicleCli.run(new String[]{"list", "--limit"}));
    }
}