package lt.vu.usecases;

import lt.vu.entities.Team;
import lt.vu.entities.Tournament;
import lt.vu.persistence.TeamDAO;
import lt.vu.persistence.TournamentDAO;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.PersistenceException;
import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

@Named
@RequestScoped
public class Tournaments {
    @Inject
    private TournamentDAO tournamentDAO;

    @Inject
    private TeamDAO teamDAO;

    private Tournament tournamentToCreate = new Tournament();
    private List<Tournament> allTournaments;
    private List<Team> allTeams;
    private List<Integer> selectedTeamIdsForCreate = new ArrayList<>();

    @PostConstruct
    public void init() {
        this.allTournaments = tournamentDAO.loadAllWithTeams();
        this.allTeams = teamDAO.loadAll();
    }

    @Transactional
    public String createTournament() {
        if (tournamentToCreate.getTitle() != null && tournamentDAO.existsByTitle(tournamentToCreate.getTitle().trim())) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Toks turnyras jau egzistuoja. Iveskite kita pavadinima.",
                            null));
            return null;
        }
        try {
            if (!selectedTeamIdsForCreate.isEmpty()) {
                List<Team> teams = teamDAO.findByIds(selectedTeamIdsForCreate);
                tournamentToCreate.setTeams(teams);
                for (Team team : teams) {
                    team.getTournaments().add(tournamentToCreate);
                }
            }
            tournamentDAO.persist(tournamentToCreate);
        } catch (PersistenceException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Nepavyko sukurti turnyro. Patikrinkite ar pavadinimas unikalus.",
                            null));
            return null;
        }
        return "tournaments?faces-redirect=true";
    }

    public Tournament getTournamentToCreate() {
        return tournamentToCreate;
    }

    public void setTournamentToCreate(Tournament tournamentToCreate) {
        this.tournamentToCreate = tournamentToCreate;
    }

    public List<Tournament> getAllTournaments() {
        return allTournaments;
    }

    public List<Team> getAllTeams() {
        return allTeams;
    }

    public List<Integer> getSelectedTeamIdsForCreate() {
        return selectedTeamIdsForCreate;
    }

    public void setSelectedTeamIdsForCreate(List<Integer> selectedTeamIdsForCreate) {
        this.selectedTeamIdsForCreate = selectedTeamIdsForCreate;
    }
}
