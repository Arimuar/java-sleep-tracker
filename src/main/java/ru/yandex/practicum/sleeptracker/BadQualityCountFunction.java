package ru.yandex.practicum.sleeptracker;

import java.util.Arrays;
import java.util.function.Function;

public class BadQualityCountFunction implements Function<SleepingSession[], SleepAnalysisResult<?>> {
    @Override
    public SleepAnalysisResult<?> apply(SleepingSession[] sessions) {
        long count = Arrays.stream(sessions)
                .filter(s -> s.getQuality() == SleepQuality.BAD)
                .count();
        return new SleepAnalysisResult<>("Количество сессий с плохим качеством", count);
    }
}
