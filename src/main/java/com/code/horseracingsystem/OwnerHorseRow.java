package com.code.horseracingsystem;

public class OwnerHorseRow {
    private final String horseId, horseName, trainer;
    private final int age;

    public OwnerHorseRow(String horseId, String horseName, int age, String trainer) {
        this.horseId = horseId; this.horseName = horseName; this.age = age; this.trainer = trainer;
    }
    public String getHorseId() { return horseId; }
    public String getHorseName() { return horseName; }
    public int getAge() { return age; }
    public String getTrainer() { return trainer; }
}
