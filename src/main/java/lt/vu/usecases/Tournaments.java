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
import java.util.Map;
import java.util.stream.Collectors;

@Named
@RequestScoped
public class Tournaments {
    @Inject
    private TournamentDAO tournamentDAO;

    @Inject
    private TeamDAO teamDAO;

    private Tournament tournamentToCreate = new Tournament();
    private Tournament tournamentToEdit;
    private List<Tournament> allTournaments;
    private List<Team> allTeams;
    private List<Integer> selectedTeamIdsForCreate = new ArrayList<>();
    private List<Integer> selectedTeamIdsForEdit = new ArrayList<>();

    @PostConstruct
    public void init() {
        this.allTournaments = tournamentDAO.loadAllWithTeams();
        this.allTeams = teamDAO.loadAll();

        Map<String, String> params = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap();
        String editIdText = params.get("tournamentId");
        if (editIdText != null && !editIdText.trim().isEmpty()) {
            try {
                Integer editId = Integer.parseInt(editIdText);
                this.tournamentToEdit = tournamentDAO.findOneWithTeams(editId);
                if (this.tournamentToEdit == null) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                    "Turnyras nerastas.",
                                    null));
                } else {
                    this.selectedTeamIdsForEdit = this.tournamentToEdit.getTeams()
                            .stream()
                            .map(Team::getId)
                            .collect(Collectors.toList());
                }
            } catch (NumberFormatException e) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                "Neteisingas turnyro ID.",
                                null));
            }
        }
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

    @Transactional
    public String updateTournamentTeams() {
        if (tournamentToEdit == null || tournamentToEdit.getId() == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Turnyras neparinktas.",
                            null));
            return null;
        }
        Tournament managedTournament = tournamentDAO.findOneWithTeams(tournamentToEdit.getId());
        if (managedTournament == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Turnyras nerastas.",
                            null));
            return null;
        }

        try {
            List<Team> oldTeams = new ArrayList<>(managedTournament.getTeams());
            for (Team oldTeam : oldTeams) {
                oldTeam.getTournaments().remove(managedTournament);
            }

            List<Team> newTeams = selectedTeamIdsForEdit.isEmpty()
                    ? new ArrayList<>()
                    : teamDAO.findByIds(selectedTeamIdsForEdit);

            for (Team newTeam : newTeams) {
                if (!newTeam.getTournaments().contains(managedTournament)) {
                    newTeam.getTournaments().add(managedTournament);
                }
            }

            managedTournament.setTeams(newTeams);
        } catch (PersistenceException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Nepavyko atnaujinti turnyro komandu.",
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

    public Tournament getTournamentToEdit() {
        return tournamentToEdit;
    }

    public List<Integer> getSelectedTeamIdsForCreate() {
        return selectedTeamIdsForCreate;
    }

    public void setSelectedTeamIdsForCreate(List<Integer> selectedTeamIdsForCreate) {
        this.selectedTeamIdsForCreate = selectedTeamIdsForCreate;
    }

    public List<Integer> getSelectedTeamIdsForEdit() {
        return selectedTeamIdsForEdit;
    }

    public void setSelectedTeamIdsForEdit(List<Integer> selectedTeamIdsForEdit) {
        this.selectedTeamIdsForEdit = selectedTeamIdsForEdit;
    }
}
