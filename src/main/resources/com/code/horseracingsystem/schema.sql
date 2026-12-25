-- The tables this app uses. Works in MySQL 8 and in the built-in H2 database.
CREATE TABLE Stable (
    stableId VARCHAR(30) PRIMARY KEY
);
CREATE TABLE Horse (
    horseId      VARCHAR(30) PRIMARY KEY,
    horseName    VARCHAR(50) NOT NULL,
    age          INT,
    gender       CHAR(1),
    registration INT NOT NULL,
    stableId     VARCHAR(30),
    FOREIGN KEY (stableId) REFERENCES Stable (stableId)
);
CREATE TABLE Owner (
    ownerId VARCHAR(30) PRIMARY KEY,
    fname   VARCHAR(30),
    lname   VARCHAR(30) NOT NULL
);
CREATE TABLE Owns (
    ownerId VARCHAR(30),
    horseId VARCHAR(30),
    PRIMARY KEY (ownerId, horseId),
    FOREIGN KEY (ownerId) REFERENCES Owner (ownerId),
    FOREIGN KEY (horseId) REFERENCES Horse (horseId)
);
CREATE TABLE Trainer (
    trainerId VARCHAR(30) PRIMARY KEY,
    fname     VARCHAR(30),
    lname     VARCHAR(30) NOT NULL,
    stableId  VARCHAR(30),
    FOREIGN KEY (stableId) REFERENCES Stable (stableId)
);
CREATE TABLE Track (
    trackName VARCHAR(50) PRIMARY KEY
);
CREATE TABLE Race (
    raceId    VARCHAR(30) PRIMARY KEY,
    raceName  VARCHAR(50) NOT NULL,
    trackName VARCHAR(50) NOT NULL,
    raceDate  DATE NOT NULL,
    raceTime  TIME NOT NULL,
    FOREIGN KEY (trackName) REFERENCES Track (trackName)
);
CREATE TABLE RaceResults (
    raceId  VARCHAR(30),
    horseId VARCHAR(30),
    results VARCHAR(15),
    prize   DECIMAL(10, 2),
    PRIMARY KEY (raceId, horseId),
    FOREIGN KEY (raceId) REFERENCES Race (raceId),
    FOREIGN KEY (horseId) REFERENCES Horse (horseId)
);
CREATE TABLE old_info (
    horseId      VARCHAR(30) PRIMARY KEY,
    horseName    VARCHAR(50),
    age          INT,
    gender       CHAR(1),
    registration INT,
    stableId     VARCHAR(30),
    deleted_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
