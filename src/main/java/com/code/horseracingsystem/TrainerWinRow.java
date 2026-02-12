package com.code.horseracingsystem;

import java.math.BigDecimal;

public class TrainerWinRow {
    private final String trainerId, firstName, lastName;
    private final BigDecimal totalWinnings;
    private final int wins, starts;

    public TrainerWinRow(String trainerId, String firstName, String lastName,
                         BigDecimal totalWinnings, int wins, int starts) {
        this.trainerId = trainerId; this.firstName = firstName; this.lastName = lastName;
        this.totalWinnings = totalWinnings; this.wins = wins; this.starts = starts;
    }
    public String getTrainerId() { return trainerId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public BigDecimal getTotalWinnings() { return totalWinnings; }
    public int getWins() { return wins; }
    public int getStarts() { return starts; }
}
