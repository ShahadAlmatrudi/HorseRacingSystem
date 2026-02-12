package com.code.horseracingsystem;

public class TrackStatRow {
    private final String trackName; private final int racesHeld, participantsTotal, participantsDistinct;
    public TrackStatRow(String trackName, int racesHeld, int participantsTotal, int participantsDistinct) {
        this.trackName = trackName; this.racesHeld = racesHeld; this.participantsTotal = participantsTotal; this.participantsDistinct = participantsDistinct;
    }
    public String getTrackName() { return trackName; }
    public int getRacesHeld() { return racesHeld; }
    public int getParticipantsTotal() { return participantsTotal; }
    public int getParticipantsDistinct() { return participantsDistinct; }
}

