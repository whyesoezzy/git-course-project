package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListLimitTest {
    @TempDir Path directory;

    @Test
    void listWithLimitPrintsLastEntriesInOrder() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("Первая", "Вторая", "Третья"));

        assertEquals(List.of("Вторая", "Третья"), runList(file, "2"));
    }

    @Test
    void listWithLimitLargerThanJournalPrintsAllEntries() throws Exception {
        Path file = directory.resolve("journal.txt");
        List<String> entries = List.of("Первая", "Вторая", "Третья");
        Files.write(file, entries);

        assertEquals(entries, runList(file, "5"));
    }

    @Test
    void listWithLimitPrintsNothingForEmptyJournal() throws Exception {
        Path file = Files.createFile(directory.resolve("journal.txt"));

        assertEquals(List.of(), runList(file, "2"));
    }

    private List<String> runList(Path file, String limit) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        String originalFile = System.getProperty("chronicle.file");

        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setProperty("chronicle.file", file.toString());
            System.setOut(captured);
            ChronicleCli.run(new String[]{"list", "--limit", limit});
        } finally {
            System.setOut(originalOut);
            if (originalFile == null) {
                System.clearProperty("chronicle.file");
            } else {
                System.setProperty("chronicle.file", originalFile);
            }
        }

        return output.toString(StandardCharsets.UTF_8).lines().collect(Collectors.toList());
    }
}