package ru.yandex.practicum.sleeptracker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class InsomniaNightsFunction implements Function<SleepingSession[], SleepAnalysisResult<?>> {

    @Override
    public SleepAnalysisResult<?> apply(SleepingSession[] sessions) {
        if (sessions.length == 0) {
            return new SleepAnalysisResult<>("Количество бессонных ночей", (long) 0);
        }

        LocalDateTime firstStart = sessions[0].getStart();
        LocalDate firstNight = firstStart.toLocalTime().isAfter(LocalTime.NOON)
                ? firstStart.toLocalDate().plusDays(1)
                : firstStart.toLocalDate();

        LocalDate lastNight = sessions[sessions.length - 1].getFinish().toLocalDate();

        if (firstNight.isAfter(lastNight)) {
            lastNight = firstNight;
        }

        Set<LocalDate> sleptNights = Arrays.stream(sessions)
                .flatMap(InsomniaNightsFunction::nightsOf)
                .collect(Collectors.toSet());

        long insomnia = firstNight.datesUntil(lastNight.plusDays(1))
                .filter(n -> !sleptNights.contains(n))
                .count();

        return new SleepAnalysisResult<>("Количество бессонных ночей", insomnia);
    }

    private static Stream<LocalDate> nightsOf(SleepingSession session) {
        LocalDateTime start = session.getStart();
        LocalDateTime finish = session.getFinish();

        LocalDate first = start.toLocalTime().isBefore(LocalTime.of(6, 0))
                ? start.toLocalDate()
                : start.toLocalDate().plusDays(1);
        LocalDate last = finish.toLocalDate();

        if (first.isAfter(last)) {
            return Stream.empty();
        }

        return first.datesUntil(last.plusDays(1))
                .filter(n -> start.isBefore(n.atTime(6, 0))
                        && finish.isAfter(n.atStartOfDay()));
    }
}