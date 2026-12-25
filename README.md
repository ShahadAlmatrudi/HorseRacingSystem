<div align="center">

<img src="docs/logo.svg" width="110" alt="Horse Racing System logo">

# Horse Racing System

A desktop app for a racing database.<br>Guests explore horses, races and winnings, and administrators keep the records up to date.

<img src="https://github.com/ShahadAlmatrudi/HorseRacingSystem/actions/workflows/tests.yml/badge.svg?branch=main" alt="Tests">
<img src="https://img.shields.io/badge/Java-17%2B-3E4A2F" alt="Java 17 or newer">
<img src="https://img.shields.io/badge/JavaFX-55633F" alt="JavaFX">
<img src="https://img.shields.io/badge/MySQL-55633F" alt="MySQL">

</div>

![Overview with totals, trainer winnings and the latest winners](docs/overview.png)

## What it does

**Guests** can see an overview, and search and sort horses, winners, trainers and tracks.

**Administrators** can add races, move horses between stables, approve trainers and delete owners. Before an owner is deleted, the app lists the horses that will be archived with them.

## Screens

| Search the horses | See every winner |
| --- | --- |
| ![Table of horses with a search box](docs/horses.png) | ![Table of race winners](docs/winners.png) |
| **Add a race** | **Delete an owner** |
| ![Form for adding a race](docs/add-race.png) | ![Confirmation before an owner is deleted](docs/confirm.png) |

## Run it

You need Java 17 or newer.

```bash
./mvnw javafx:run
```

It starts with a built-in demo database of made-up records, so there is nothing to set up. Run the tests with `./mvnw test`.

### Use your own MySQL database

Create the tables with [`schema.sql`](src/main/resources/com/code/horseracingsystem/schema.sql), then set these before starting the app:

```bash
export RACING_DB_URL="jdbc:mysql://localhost:3306/your_database"
export RACING_DB_USER="your_user"
export RACING_DB_PASSWORD="your_password"
```

Deleting an owner also needs a stored procedure named `sp_delete_owner_cascade` in that database.

## How it is built

- `RacingRepository` holds all the SQL. Every value is passed as a parameter, which prevents SQL injection.
- `Database` connects to MySQL, or fills an H2 database with sample records.
- `Background` runs queries away from the window, so a slow server does not freeze it.
- `Screens` and `MainApp` build the interface.

The guest and admin switch shows two sets of screens. It is not a login.

Made with Java, JavaFX, JDBC, MySQL, H2, Maven and JUnit. It began as a university project by a team of two.
