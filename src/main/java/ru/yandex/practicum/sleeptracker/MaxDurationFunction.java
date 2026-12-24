package ru.yandex.practicum.sleeptracker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Function;

public class MaxDurationFunction implements Function<SleepingSession[], SleepAnalysisResult<?>> {
    @Override
    public SleepAnalysisResult<?> apply(SleepingSession[] sessions) {
        long max = Arrays.stream(sessions)
                .mapToLong(SleepingSession::getDurationMinutes)
                .max()
                .orElse(0);
        return new SleepAnalysisResult<>("Максимальная продолжительность сессии (мин)", max);
    }
}
