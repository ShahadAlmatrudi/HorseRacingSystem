package com.code.horseracingsystem;

import java.math.BigDecimal;
import java.time.LocalDate;

/** The rows the screens show. */
public final class Records {
    private Records() { }

    /** Something that can be picked from a list. */
    public record Option(String id, String label) {
        @Override
        public String toString() { return label; }
    }

    public record Totals(int horses, int trainers, int races, BigDecimal prizes) { }
    public record Horse(String id, String name, int age, String gender, String stable, String owners) { }
    public record Win(LocalDate date, String race, String track, String horse, String trainer, BigDecimal prize) { }
    public record TrainerTotal(String name, String stable, BigDecimal winnings, int wins, int starts) { }
    public record TrackTotal(String name, int races, int entries, int horses) { }
    public record ArchivedHorse(String id, String name, int age, String gender, String stable, String deletedAt) { }
}
