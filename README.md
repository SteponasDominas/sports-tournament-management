# Sports Tournament Management

A Java web application developed for a Vilnius University software engineering lab. It demonstrates relational data modelling, persistence, transaction management and server-rendered interfaces.

## Features

- Create and manage sports teams, athletes and tournaments.
- Associate athletes with teams and teams with tournaments.
- Compare JPA and MyBatis data access approaches.
- Use declarative transactions in application use cases.

## Technology stack

Java 8 target, Jakarta EE 8, JSF, JPA, MyBatis, H2, Maven, WildFly 26.

## Data model

- `Team`, `Athlete`, `Tournament`.
- Athletes belong to a team (many-to-one / one-to-many).
- Teams and tournaments have a many-to-many relationship via `TEAM_TOURNAMENT`.

## Application structure

| Component | Purpose |
| --- | --- |
| `index.xhtml` | List teams and create a new team |
| `athletes.xhtml` | View team athletes and add a new athlete |
| `tournaments.xhtml` | Manage tournaments and their associated teams |
| `myBatis/tournaments.xhtml` | Demonstrate MyBatis insert and update operations |
| `TeamDAO`, `AthleteDAO`, `TournamentDAO` | JPA data access |
| `TournamentMapper` | MyBatis data access |

Transaction boundaries are declared using `@Transactional` in use-case methods.

## Running locally

1. Open the Maven project using `pom.xml` in IntelliJ IDEA.
2. Configure WildFly 26 as the application server.
3. Configure the `psk-lab1:war exploded` deployment artifact.
4. Ensure `WEB-INF/psk-ds.xml` is deployed.
5. Start the server and open http://localhost:8080/psk-lab1/.

## Academic context

This repository is an individual university laboratory project focused on persistence techniques and enterprise application development. See [LAB1_DOKUMENTACIJA.md](LAB1_DOKUMENTACIJA.md) for the original lab documentation in Lithuanian.
