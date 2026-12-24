package ru.yandex.practicum.sleeptracker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class ChronotypeFunction implements Function<SleepingSession[], SleepAnalysisResult<?>> {

    private static final LocalTime OWL_BED = LocalTime.of(23, 0);
    private static final LocalTime OWL_WAKE = LocalTime.of(9, 0);
    private static final LocalTime LARK_BED = LocalTime.of(22, 0);
    private static final LocalTime LARK_WAKE = LocalTime.of(7, 0);

    @Override
    public SleepAnalysisResult<?> apply(SleepingSession[] sessions) {
        Map<Chronotype, Long> counts = Arrays.stream(sessions)
                .filter(ChronotypeFunction::isNightSession)
                .map(ChronotypeFunction::classify)
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()));

        long owls = counts.getOrDefault(Chronotype.OWL, 0L);
        long larks = counts.getOrDefault(Chronotype.LARK, 0L);
        long pigeons = counts.getOrDefault(Chronotype.PIGEON, 0L);

        Chronotype result;
        if (owls > larks && owls > pigeons) {
            result = Chronotype.OWL;
        } else if (larks > owls && larks > pigeons) {
            result = Chronotype.LARK;
        } else {
            result = Chronotype.PIGEON;
        }

        return new SleepAnalysisResult<>("Хронотип пользователя", result.getName());
    }

    private static boolean isNightSession(SleepingSession session) {
        LocalDateTime start = session.getStart();
        LocalDateTime finish = session.getFinish();

        LocalDate first = start.toLocalTime().isBefore(LocalTime.of(6, 0))
                ? start.toLocalDate()
                : start.toLocalDate().plusDays(1);
        LocalDate last = finish.toLocalDate();

        return first.datesUntil(last.plusDays(1))
                .anyMatch(n -> start.isBefore(n.atTime(6, 0))
                        && finish.isAfter(n.atStartOfDay()));
    }

    private static Chronotype classify(SleepingSession session) {
        LocalTime bed = session.getStart().toLocalTime();
        LocalTime wake = session.getFinish().toLocalTime();

        if (bed.isAfter(OWL_BED) && wake.isAfter(OWL_WAKE)) {
            return Chronotype.OWL;
        }
        if (bed.isBefore(LARK_BED) && wake.isBefore(LARK_WAKE)) {
            return Chronotype.LARK;
        }
        return Chronotype.PIGEON;
    }
}
