package ru.yandex.practicum.sleeptracker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Function;

public class AverageDurationFunction implements Function<SleepingSession[], SleepAnalysisResult<?>> {
    @Override
    public SleepAnalysisResult<?> apply(SleepingSession[] sessions) {
        double avg = Arrays.stream(sessions)
                .mapToLong(SleepingSession::getDurationMinutes)
                .average()
                .orElse(0);
        return new SleepAnalysisResult<>("Средняя продолжительность сессии (мин)", avg);
    }
}
