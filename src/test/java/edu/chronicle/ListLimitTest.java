package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListLimitTest {
    @TempDir
    Path directory;

    private List<String> list(String... args) throws Exception {
        Journal journal = new Journal(directory.resolve("journal.txt"), Clock.systemUTC());
        return ChronicleCli.listEntries(journal, args);
    }

    @Test
    void returnsLastEntriesInFileOrder() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("Первая", "Вторая", "Третья"));
        Files.writeString(directory.resolve("journal.txt.1"), "Архивная запись");
        byte[] before = Files.readAllBytes(file);

        assertEquals(List.of("Вторая", "Третья"), list("list", "--limit", "2"));
        assertArrayEquals(before, Files.readAllBytes(file));
    }

    @Test
    void returnsAllEntriesWithoutLimitOrWhenLimitExceedsSize() throws Exception {
        List<String> entries = List.of("Первая", "Вторая", "Третья");
        Files.write(directory.resolve("journal.txt"), entries);

        assertEquals(entries, list("list"));
        assertEquals(entries, list("list", "--limit", "5"));
    }

    @Test
    void handlesMissingAndEmptyJournal() throws Exception {
        Path file = directory.resolve("journal.txt");

        assertTrue(list("list", "--limit", "2").isEmpty());
        assertFalse(Files.exists(file));

        Files.createFile(file);
        assertTrue(list("list", "--limit", "2").isEmpty());
    }

    @Test
    void rejectsMissingOrInvalidLimit() {
        assertThrows(IllegalArgumentException.class, () -> list("list", "--limit"));

        for (String invalid : List.of("0", "-1", "abc", "1.5")) {
            assertThrows(IllegalArgumentException.class,
                    () -> list("list", "--limit", invalid));
        }
    }
}