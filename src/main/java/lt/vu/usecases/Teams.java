package lt.vu.usecases;

import lt.vu.entities.Team;
import lt.vu.persistence.TeamDAO;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.PersistenceException;
import javax.transaction.Transactional;
import java.util.List;

@Named
@RequestScoped
public class Teams {
    private static final String TEAM_NAME_INPUT_ID = "teamCreateForm:teamNameInput";

    @Inject
    private TeamDAO teamDAO;

    private Team teamToCreate = new Team();
    private List<Team> allTeams;
    private String errorMessage;

    @PostConstruct
    public void init() {
        loadAll();
    }

    @Transactional
    public String createTeam() {
        errorMessage = null;
        if (teamToCreate.getName() != null && teamDAO.existsByName(teamToCreate.getName().trim())) {
            errorMessage = "Tokia komanda jau egzistuoja. Iveskite kita pavadinima.";
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            errorMessage,
                            null));
            FacesContext.getCurrentInstance().addMessage(TEAM_NAME_INPUT_ID,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Tokia komanda jau egzistuoja.",
                            null));
            return null;
        }
        try {
            teamDAO.persist(teamToCreate);
        } catch (PersistenceException e) {
            errorMessage = "Nepavyko sukurti komandos. Patikrinkite ar pavadinimas unikalus.";
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            errorMessage,
                            null));
            return null;
        }
        return "index?faces-redirect=true";
    }

    private void loadAll() {
        this.allTeams = teamDAO.loadAll();
    }

    public Team getTeamToCreate() {
        return teamToCreate;
    }

    public void setTeamToCreate(Team teamToCreate) {
        this.teamToCreate = teamToCreate;
    }

    public List<Team> getAllTeams() {
        return allTeams;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
