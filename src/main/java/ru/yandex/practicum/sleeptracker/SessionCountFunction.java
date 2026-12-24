package ru.yandex.practicum.sleeptracker;

import java.util.function.Function;

public class SessionCountFunction implements Function<SleepingSession[], SleepAnalysisResult<?>> {
    @Override
    public SleepAnalysisResult<?> apply(SleepingSession[] sessions) {
        return new SleepAnalysisResult<>("Всего сессий сна", (long) sessions.length);
    }
}
