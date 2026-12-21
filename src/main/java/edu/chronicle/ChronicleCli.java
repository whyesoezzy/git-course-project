package edu.chronicle;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;

public final class ChronicleCli {
    private ChronicleCli() {}

    public static void main(String[] args) {
        try {
            run(args);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    static void run(String[] args) throws IOException {
        if (args.length == 0) {
            throw new IllegalArgumentException("Usage: add <text> | list | search <YYYY-MM-DD>");
        }
        Path path = Path.of(System.getProperty("chronicle.file", "journal.txt"));
        Journal journal = new Journal(path, Clock.systemUTC());
        switch (args[0]) {
            case "add":
                if (args.length < 2) {
                    throw new IllegalArgumentException("add requires text.");
                }
                journal.add(String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)));
                System.out.println("Entry added.");
                break;
            case "list":
                if (args.length == 1) {
                    journal.list().forEach(System.out::println);
                } else if (args.length == 3 && "--limit".equals(args[1])) {
                    int limit;
                    try {
                        limit = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Limit must be a positive integer.");
                    }
                    if (limit < 1) {
                        throw new IllegalArgumentException("Limit must be a positive integer.");
                    }
                    journal.list(limit).forEach(System.out::println);
                } else {
                    throw new IllegalArgumentException("Usage: list [--limit N]");
                }
                break;
            case "search":
                if (args.length != 2) {
                    throw new IllegalArgumentException("Usage: search <YYYY-MM-DD>");
                }
                LocalDate date;
                try {
                    date = LocalDate.parse(args[1]);
                } catch (java.time.format.DateTimeParseException e) {
                    throw new IllegalArgumentException("Date must be YYYY-MM-DD.");
                }
                journal.search(date).forEach(System.out::println);
                break;
            default:
                throw new IllegalArgumentException("Unknown command: " + args[0]);
        }
    }
}
