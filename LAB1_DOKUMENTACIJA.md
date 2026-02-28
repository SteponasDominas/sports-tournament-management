# LAB1 dokumentacija (sprendimai ir argumentai)

## 1. Domenas ir DB modelis

Pasirinktas domenas:

- `Team` (komanda)
- `Athlete` (sportininkas)
- `Tournament` (turnyras)

Rysiai:

1. `Team (1) - (*) Athlete`
   - JPA: `Athlete.team` (`@ManyToOne`) ir `Team.athletes` (`@OneToMany(mappedBy="team")`).
   - DB: `ATHLETE.TEAM_ID` kaip FK i `TEAM.ID`.

2. `Team (*) - (*) Tournament`
   - JPA: `Team.tournaments` (`@ManyToMany`) + `Tournament.teams` (`@ManyToMany(mappedBy="tournaments")`).
   - DB: tarpine lentele `TEAM_TOURNAMENT` su `TEAM_ID` ir `TOURNAMENT_ID`.

Taip gaunamos 3 pagrindines lenteles + 1 tarpine, kaip ir reikalauta.

## 2. JPA lauku ir stulpeliu atitikimas

- `@Entity` nurodo, kad klase mapinama i DB lentele.
- `@Table(name = "...")` leidzia nurodyti lenteles pavadinima.
- `@Column(name = "...")` leidzia lauka pavadinti kitaip nei stulpelis.
  - Pvz. Java laukas `fullName` mapinamas i DB stulpeli `FULL_NAME`.

Jei norime, kad Java laukas ir DB stulpelis skirtusi, visada naudojame `@Column(name = "STULPELIS")`.

## 3. MyBatis lauku ir stulpeliu atitikimas

MyBatis dalyje mapinimas daromas `TournamentMapper.xml` faile:

- `<id column="ID" property="id"/>`
- `<result column="TITLE" property="title"/>`

Taigi MyBatis esybe (`TournamentMyBatis`) yra paprasta POJO klase, o atitikimas su DB aprasomas XML maperyje.

## 4. UI ir use-case igyvendinimas

### Puslapiai

- `index.xhtml`
  - rodo komandas
  - leidzia sukurti komanda
  - navigacija i sportininku ir turnyru puslapius

- `athletes.xhtml`
  - rodo pasirinktos komandos sportininkus
  - leidzia prideti sportininka tai komandai
  - naudojamas rysis `Team -> Athletes`

- `tournaments.xhtml`
  - rodo turnyrus ir ju komandas
  - leidzia sukurti turnyra ir priskirti kelias komandas per `h:selectManyCheckbox`
  - naudojamas rysis `Tournament <-> Teams`

- `myBatis/tournaments.xhtml`
  - rodo turnyrus per MyBatis
  - turi insert ir update formas per MyBatis mapperi

### Data binding

JSF formos bindina duomenis i bean objektus:

- `teams.teamToCreate`
- `athletesForTeam.athleteToCreate`
- `tournaments.tournamentToCreate`
- `tournamentsMyBatis.tournamentToCreate` / `tournamentToUpdate`

## 5. CDI komponentai ir scopes

CDI komponentais tampa klases su CDI anotacijomis (`@Named`, `@Model`, `@ApplicationScoped`, ir pan.).

Naudoti scope:

- `@RequestScoped` (`AthletesForTeam`, `Tournaments`)
  - bean gyvuoja vieno HTTP request metu
- `@Model` (`Teams`, `TournamentsMyBatis`)
  - yra `@Named + @RequestScoped` kombinacija
- `@ApplicationScoped` (`Resources`, `MyBatisResources`, DAO klasese)
  - viena instancija visai aplikacijai

`@Inject` naudojama priklausomybems suleisti (DAO i use-case, `EntityManager` i DAO, mapperis i MyBatis use-case).

## 6. DAO sluoksnis ir transakcijos

JPA DAO:

- `TeamDAO`
- `AthleteDAO`
- `TournamentDAO`

MyBatis DAO:

- `TournamentMapper` (+ XML mapperis)

Transakcijos valdomos deklaratyviai su `@Transactional` use-case metoduose.
Rankinio `begin()/commit()` nera.

## 7. ORM/JPA vs DataMapper/MyBatis (trumpai)

JPA (ORM):

- + patogus objektinis modelis su rysiais, kaskadomis, lazy/eager.
- + maziau SQL ranka.
- - sudetingesni SQL scenarijai gali buti maziau tiesmuki.

MyBatis (DataMapper):

- + pilna SQL kontrole, lengva optimizuoti konkrecia uzklausa.
- + aiskus mapinimas XML/annotacijomis.
- - daugiau rankinio mapinimo ir SQL prieziuros.

Kada ka naudoti:

- Daug verslo logikos ir rysiu - daznai patogiau JPA.
- SQL-heavy ar precizines uzklausos - daznai patogiau MyBatis.

