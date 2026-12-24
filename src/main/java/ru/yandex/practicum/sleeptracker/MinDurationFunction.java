package ru.yandex.practicum.sleeptracker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Function;

public class MinDurationFunction implements Function<SleepingSession[], SleepAnalysisResult<?>> {
    @Override
    public SleepAnalysisResult<?> apply(SleepingSession[] sessions) {
        long min = Arrays.stream(sessions)
                .mapToLong(SleepingSession::getDurationMinutes)
                .min()
                .orElse(0);
        return new SleepAnalysisResult<>("Минимальная продолжительность сессии (мин)", min);
    }
}
