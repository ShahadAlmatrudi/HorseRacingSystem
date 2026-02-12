package com.code.horseracingsystem;

import java.math.BigDecimal;
import java.time.LocalDate;

public class WinnerRow {
    // Fields for Trainer, Winning Horse, and Winning Race details
    private final String trainerId, trainerFirst, trainerLast, horseId, horseName, raceId, raceName, trackName;
    private final LocalDate raceDate;
    private final BigDecimal prize;

    public WinnerRow(String trainerId, String trainerFirst, String trainerLast,
                     String horseId, String horseName, String raceId, String raceName,
                     String trackName, LocalDate raceDate, BigDecimal prize) {
        this.trainerId = trainerId;
        this.trainerFirst = trainerFirst;
        this.trainerLast = trainerLast;
        this.horseId = horseId;
        this.horseName = horseName;
        this.raceId = raceId;
        this.raceName = raceName;
        this.trackName = trackName;
        this.raceDate = raceDate;
        this.prize = prize;
    }

    // Standard public getter methods (Required by JavaFX TableView)
    public String getTrainerId() { return trainerId; }
    public String getTrainerFirst() { return trainerFirst; }
    public String getTrainerLast() { return trainerLast; }
    public String getHorseId() { return horseId; }
    public String getHorseName() { return horseName; }
    public String getRaceId() { return raceId; }
    public String getRaceName() { return raceName; }
    public String getTrackName() { return trackName; }
    public LocalDate getRaceDate() { return raceDate; }
    public BigDecimal getPrize() { return prize; }
}