package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ChronicleCiiTest {
    @TempDir Path directory;

    private List<String> runCli(Path file, String... args) throws Exception {
        System.setProperty("chronicle.file", file.toString());
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            ChronicleCli.run(args);
        } finally {
            System.setOut(originalOut);
            System.clearProperty("chronicle.file");
        }
        String output = buffer.toString(StandardCharsets.UTF_8).trim();
        return output.isEmpty() ? List.of() : List.of(output.split("\\R"));
    }

    @Test
    void listWithLimitReturnsLastNEntries() throws Exception {
        Path file = directory.resolve("journal.txt");
        runCli(file, "add", "first");
        runCli(file, "add", "second");
        runCli(file, "add", "third");

        List<String> lines = runCli(file, "list", "--limit", "2");
        assertEquals(2, lines.size());
        assertTrue(lines.get(0).endsWith("second"));
        assertTrue(lines.get(1).endsWith("third"));
    }

    @Test void listWithLimitGreaterThanSizeReturnsAllEntries() throws Exception {
        Path file = directory.resolve("journal.txt");
        runCli(file, "add", "only-entry");

        List<String> lines = runCli(file, "list", "--limit", "10");
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).endsWith("only-entry"));
    }

    @Test void listWithLimitOnEmptyJournalReturnsEmptyOutput() throws Exception {
        Path file = directory.resolve("missing.txt");
        assertTrue(runCli(file, "list", "--limit", "5").isEmpty());
    }

    @Test void listRejectsInvalidLimitArguments() {
        Path file = directory.resolve("journal.txt");
        for (String[] badArgs : List.of(
                new String[]{"list", "--limit"},
                new String[]{"list", "--limit", "0"},
                new String[]{"list", "--limit", "-3"},
                new String[]{"list", "--limit", "abc"},
                new String[]{"list", "--limit", "2", "extra"},
                new String[]{"list", "--unknown", "2"}
        )) {
            assertThrows(IllegalArgumentException.class, () -> runCli(file, badArgs));
        }
    }
}
