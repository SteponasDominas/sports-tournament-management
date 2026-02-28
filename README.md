# PSK laboratorinis 1

Projektas igyvendina minimalius 1 laboratorinio reikalavimus:

- 3 esybes: `Team`, `Athlete`, `Tournament`.
- Rysiai:
  - `Athlete (* -> 1 Team)` (`many-to-one` / `one-to-many`).
  - `Team (* <-> * Tournament)` (`many-to-many`) per tarpine lentele `TEAM_TOURNAMENT`.
- UI su JSF:
  - `index.xhtml` - komandos + naujos komandos forma.
  - `athletes.xhtml` - komandos sportininkai + naujo sportininko forma.
  - `tournaments.xhtml` - turnyrai su komandu sarasu + naujo turnyro forma su `selectManyCheckbox`.
  - `myBatis/tournaments.xhtml` - MyBatis insert/update demonstracija.
- Duomenu prieiga:
  - JPA DAO: `TeamDAO`, `AthleteDAO`, `TournamentDAO`.
  - MyBatis DAO: `TournamentMapper`.
- Transakcijos: deklaratyvios per `@Transactional` use-case metoduose.

## Paleidimas

1. IntelliJ atidaryti projekta per `pom.xml`.
2. WildFly 26 sukonfiguruoti kaip application server.
3. Artifact: `psk-lab1:war exploded`.
4. Isitikinti, kad deploy'inamas `WEB-INF/psk-ds.xml`.
5. Paleisti serveri ir atidaryti:
   - `http://localhost:8080/psk-lab1/`

