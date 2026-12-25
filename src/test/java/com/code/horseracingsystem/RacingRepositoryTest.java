package com.code.horseracingsystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Runs every query against a fresh demo database. */
class RacingRepositoryTest {
    private RacingRepository racing;

    @BeforeEach
    void createDatabase() throws SQLException { racing = new RacingRepository(Database.demo(UUID.randomUUID().toString())); }

    @Test
    void readsEveryScreen() throws SQLException {
        assertEquals(16, racing.totals().horses());
        assertEquals(16, racing.horses().size());
        assertEquals(12, racing.wins().size());
        assertEquals(5, racing.trainers().size());
        assertEquals(4, racing.tracks().size());
        assertEquals(12, racing.tracks().stream().mapToInt(Records.TrackTotal::races).sum());
        assertTrue(racing.archive().isEmpty());
    }

    @Test
    void trainersAreRankedByWinnings() throws SQLException {
        List<Records.TrainerTotal> trainers = racing.trainers();
        for (int i = 1; i < trainers.size(); i++) {
            assertTrue(trainers.get(i - 1).winnings().compareTo(trainers.get(i).winnings()) >= 0);
        }
        assertEquals(12, trainers.stream().mapToInt(Records.TrainerTotal::wins).sum());
    }

    @Test
    void raceIdsMustBeUnique() throws SQLException {
        LocalDate day = LocalDate.of(2027, 1, 8);
        racing.addRace("r99", "Test Race", "Valley Park", day, LocalTime.of(16, 30));
        assertEquals(13, racing.totals().races());
        assertThrows(IllegalArgumentException.class,
                () -> racing.addRace("r99", "Again", "Valley Park", day, LocalTime.of(16, 30)));
    }

    @Test
    void movesHorsesAndTrainers() throws SQLException {
        racing.moveHorse("h1", "Oakridge");
        racing.approveTrainer("t5", "Redsand");
        assertTrue(racing.horseOptions().stream().anyMatch(horse -> horse.label().equals("Desert Wind, now in Oakridge")));
        assertTrue(racing.trainerOptions().stream().anyMatch(trainer -> trainer.label().endsWith("Nasser, now in Redsand")));
        assertThrows(IllegalArgumentException.class, () -> racing.moveHorse("missing", "Oakridge"));
    }

    @Test
    void deletingAnOwnerArchivesOnlyHorsesNobodyElseOwns() throws SQLException {
        List<String> expected = racing.horsesOnlyOwnedBy("o1");
        assertFalse(expected.contains("Desert Wind")); // shared with another owner
        racing.deleteOwner("o1");
        assertEquals(expected, racing.archive().stream().map(Records.ArchivedHorse::name).sorted().toList());
        assertEquals(16 - expected.size(), racing.horses().size());
        assertTrue(racing.horses().stream().anyMatch(horse -> horse.name().equals("Desert Wind")));
        assertEquals(5, racing.ownerOptions().size());
    }

    @Test
    void deletingAnUnknownOwnerChangesNothing() throws SQLException {
        assertThrows(IllegalArgumentException.class, () -> racing.deleteOwner("nobody"));
        assertEquals(16, racing.horses().size());
    }
}
