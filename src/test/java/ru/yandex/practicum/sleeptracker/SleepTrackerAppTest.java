package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SleepTrackerAppTest {


    private SleepingSession session(String start, String finish, SleepQuality quality) {
        return new SleepingSession(
                LocalDateTime.parse(start),
                LocalDateTime.parse(finish),
                quality);
    }

    @Test
    void sessionCount_countsAllSessions() {
        SleepingSession[] sessions = {
                session("2025-10-01T22:00", "2025-10-02T08:00", SleepQuality.GOOD),
                session("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.NORMAL),
                session("2025-10-03T14:00", "2025-10-03T15:00", SleepQuality.BAD)
        };
        SleepAnalysisResult<?> result = new SessionCountFunction().apply(sessions);
        assertEquals(3L, result.getValue());
    }

    @Test
    void sessionCount_emptyArrayReturnsZero() {
        SleepAnalysisResult<?> result = new SessionCountFunction().apply(new SleepingSession[0]);
        assertEquals(0L, result.getValue());
    }


    @Test
    void minDuration_returnsSmallestDuration() {
        SleepingSession[] sessions = {
                session("2025-10-01T22:00", "2025-10-02T08:00", SleepQuality.GOOD),
                session("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL)
        };
        SleepAnalysisResult<?> result = new MinDurationFunction().apply(sessions);
        assertEquals(60L, result.getValue());
    }

    @Test
    void minDuration_singleSession() {
        SleepingSession[] sessions = {
                session("2025-10-01T22:00", "2025-10-02T08:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new MinDurationFunction().apply(sessions);
        assertEquals(600L, result.getValue());
    }

    @Test
    void minDuration_emptyArrayReturnsZero() {
        SleepAnalysisResult<?> result = new MinDurationFunction().apply(new SleepingSession[0]);
        assertEquals(0L, result.getValue());
    }


    @Test
    void maxDuration_returnsLargestDuration() {
        SleepingSession[] sessions = {
                session("2025-10-01T22:00", "2025-10-02T08:00", SleepQuality.GOOD),
                session("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL)
        };
        SleepAnalysisResult<?> result = new MaxDurationFunction().apply(sessions);
        assertEquals(600L, result.getValue());
    }

    @Test
    void maxDuration_singleSession() {
        SleepingSession[] sessions = {
                session("2025-10-01T14:00", "2025-10-01T15:00", SleepQuality.BAD)
        };
        SleepAnalysisResult<?> result = new MaxDurationFunction().apply(sessions);
        assertEquals(60L, result.getValue());
    }

    @Test
    void maxDuration_emptyArrayReturnsZero() {
        SleepAnalysisResult<?> result = new MaxDurationFunction().apply(new SleepingSession[0]);
        assertEquals(0L, result.getValue());
    }


    @Test
    void averageDuration_calculatesAverage() {
        SleepingSession[] sessions = {
                session("2025-10-01T22:00", "2025-10-02T08:00", SleepQuality.GOOD),
                session("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL)
        };
        SleepAnalysisResult<?> result = new AverageDurationFunction().apply(sessions);
        assertEquals(330.0, (double) result.getValue(), 0.01);
    }

    @Test
    void averageDuration_singleSession() {
        SleepingSession[] sessions = {
                session("2025-10-01T22:00", "2025-10-02T08:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new AverageDurationFunction().apply(sessions);
        assertEquals(600.0, (double) result.getValue(), 0.01);
    }

    @Test
    void averageDuration_emptyArrayReturnsZero() {
        SleepAnalysisResult<?> result = new AverageDurationFunction().apply(new SleepingSession[0]);
        assertEquals(0.0, (double) result.getValue(), 0.01);
    }


    @Test
    void badQualityCount_countsBadSessions() {
        SleepingSession[] sessions = {
                session("2025-10-01T22:00", "2025-10-02T08:00", SleepQuality.BAD),
                session("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.GOOD),
                session("2025-10-03T23:00", "2025-10-04T07:00", SleepQuality.BAD)
        };
        SleepAnalysisResult<?> result = new BadQualityCountFunction().apply(sessions);
        assertEquals(2L, result.getValue());
    }

    @Test
    void badQualityCount_noBadSessions() {
        SleepingSession[] sessions = {
                session("2025-10-01T22:00", "2025-10-02T08:00", SleepQuality.GOOD),
                session("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.NORMAL)
        };
        SleepAnalysisResult<?> result = new BadQualityCountFunction().apply(sessions);
        assertEquals(0L, result.getValue());
    }

    @Test
    void badQualityCount_emptyArrayReturnsZero() {
        SleepAnalysisResult<?> result = new BadQualityCountFunction().apply(new SleepingSession[0]);
        assertEquals(0L, result.getValue());
    }

    @Test
    void insomnia_noSkippedNights() {
        SleepingSession[] sessions = {
                session("2025-10-01T23:00", "2025-10-02T07:00", SleepQuality.GOOD),
                session("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.GOOD),
                session("2025-10-03T23:00", "2025-10-04T07:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new InsomniaNightsFunction().apply(sessions);
        assertEquals(0L, result.getValue());
    }

    @Test
    void insomnia_oneSkippedNightInMiddle() {
        SleepingSession[] sessions = {
                session("2025-10-01T23:00", "2025-10-02T07:00", SleepQuality.GOOD),
                session("2025-10-03T23:00", "2025-10-04T07:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new InsomniaNightsFunction().apply(sessions);
        assertEquals(1L, result.getValue());
    }

    @Test
    void insomnia_sleepAfterMidnightCountsAsSlept() {
        SleepingSession[] sessions = {
                session("2025-10-02T02:00", "2025-10-02T07:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new InsomniaNightsFunction().apply(sessions);
        assertEquals(0L, result.getValue());
    }

    @Test
    void insomnia_sleepOnlyMorningIsInsomnia() {
        SleepingSession[] sessions = {
                session("2025-10-02T07:00", "2025-10-02T11:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new InsomniaNightsFunction().apply(sessions);
        assertEquals(1L, result.getValue());
    }

    @Test
    void insomnia_daySessionDoesNotCountAsSlept() {
        SleepingSession[] sessions = {
                session("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new InsomniaNightsFunction().apply(sessions);
        assertEquals(1L, result.getValue());
    }

    @Test
    void insomnia_firstSessionAfterNoonShiftsFirstNight() {
        SleepingSession[] sessions = {
                session("2025-10-01T13:00", "2025-10-01T14:00", SleepQuality.GOOD),
                session("2025-10-02T23:00", "2025-10-03T07:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new InsomniaNightsFunction().apply(sessions);
        assertEquals(1L, result.getValue());
    }

    @Test
    void insomnia_emptyArrayReturnsZero() {
        SleepAnalysisResult<?> result = new InsomniaNightsFunction().apply(new SleepingSession[0]);
        assertEquals(0L, result.getValue());
    }

    @Test
    void chronotype_detectsOwl() {
        SleepingSession[] sessions = {
                session("2025-10-01T23:30", "2025-10-02T10:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new ChronotypeFunction().apply(sessions);
        assertEquals("Сова", result.getValue());
    }

    @Test
    void chronotype_detectsLark() {
        SleepingSession[] sessions = {
                session("2025-10-01T21:00", "2025-10-02T06:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new ChronotypeFunction().apply(sessions);
        assertEquals("Жаворонок", result.getValue());
    }

    @Test
    void chronotype_detectsPigeon() {
        SleepingSession[] sessions = {
                session("2025-10-01T22:30", "2025-10-02T07:30", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new ChronotypeFunction().apply(sessions);
        assertEquals("Голубь", result.getValue());
    }

    @Test
    void chronotype_tieGivesPigeon() {
        SleepingSession[] sessions = {
                session("2025-10-01T23:30", "2025-10-02T10:00", SleepQuality.GOOD),
                session("2025-10-02T21:00", "2025-10-03T06:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new ChronotypeFunction().apply(sessions);
        assertEquals("Голубь", result.getValue());
    }

    @Test
    void chronotype_majorityOwlWins() {
        SleepingSession[] sessions = {
                session("2025-10-01T23:30", "2025-10-02T10:00", SleepQuality.GOOD),
                session("2025-10-02T23:30", "2025-10-03T10:00", SleepQuality.GOOD),
                session("2025-10-03T21:00", "2025-10-04T06:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new ChronotypeFunction().apply(sessions);
        assertEquals("Сова", result.getValue());
    }

    @Test
    void chronotype_daySessionIgnored() {
        SleepingSession[] sessions = {
                session("2025-10-01T14:00", "2025-10-01T15:00", SleepQuality.GOOD)
        };
        SleepAnalysisResult<?> result = new ChronotypeFunction().apply(sessions);
        assertEquals("Голубь", result.getValue());
    }

    @Test
    void chronotype_emptyArrayGivesPigeon() {
        SleepAnalysisResult<?> result = new ChronotypeFunction().apply(new SleepingSession[0]);
        assertEquals("Голубь", result.getValue());
    }
}