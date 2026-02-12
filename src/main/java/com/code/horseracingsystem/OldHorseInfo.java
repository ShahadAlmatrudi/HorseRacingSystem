package com.code.horseracingsystem;

public class OldHorseInfo {
    private String horseId, horseName, gender, stableId, deletedAt;
    private int age, registration;

    public OldHorseInfo(String horseId, String horseName, int age, String gender, int registration, String stableId, String deletedAt) {
        this.horseId = horseId;
        this.horseName = horseName;
        this.age = age;
        this.gender = gender;
        this.registration = registration;
        this.stableId = stableId;
        this.deletedAt = deletedAt;
    }

    // Getters
    public String getHorseId() { return horseId; }
    public String getHorseName() { return horseName; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public int getRegistration() { return registration; }
    public String getStableId() { return stableId; }
    public String getDeletedAt() { return deletedAt; }
}
