package ru.yandex.practicum.sleeptracker;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

public class SleepTrackerApp {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    private final List<Function<SleepingSession[], SleepAnalysisResult<?>>> functions = new ArrayList<>();

    public SleepTrackerApp() {
        functions.add(new SessionCountFunction());
        functions.add(new MinDurationFunction());
        functions.add(new MaxDurationFunction());
        functions.add(new AverageDurationFunction());
        functions.add(new BadQualityCountFunction());
        functions.add(new InsomniaNightsFunction());
        functions.add(new ChronotypeFunction());
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Укажите полный путь к файлу с логом сна:");
        String filePath = scanner.nextLine().trim();

        if (filePath.isEmpty() && args.length > 0) {
            filePath = args[0];
            ;
        }

        if (filePath.isEmpty()) {
            System.out.println("Путь к файлу не указан.");
            return;
        }

        try {
            SleepingSession[] sessions = readSessions(filePath);
            SleepTrackerApp app = new SleepTrackerApp();
            app.functions.stream()
                    .map(f -> f.apply(sessions))
                    .forEach(r -> System.out.println(r.getDescription() + ": " + r.getValue()));
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    private static SleepingSession[] readSessions(String filePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(
                Paths.get(filePath), StandardCharsets.UTF_8)) {
            return reader.lines()
                    .filter(line -> !line.isBlank())
                    .map(SleepTrackerApp::parseLine)
                    .toArray(SleepingSession[]::new);
        }
    }

    static SleepingSession parseLine(String line) {
        String[] parts = line.split(";");
        LocalDateTime start = LocalDateTime.parse(parts[0].trim(), FORMATTER);
        LocalDateTime finish = LocalDateTime.parse(parts[1].trim(), FORMATTER);
        SleepQuality quality = SleepQuality.valueOf(parts[2].trim());
        return new SleepingSession(start, finish, quality);
    }
}