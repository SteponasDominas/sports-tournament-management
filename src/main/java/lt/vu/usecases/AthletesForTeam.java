package lt.vu.usecases;

import lt.vu.entities.Athlete;
import lt.vu.entities.Team;
import lt.vu.persistence.AthleteDAO;
import lt.vu.persistence.TeamDAO;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.PersistenceException;
import javax.transaction.Transactional;
import java.util.Map;

@Named
@RequestScoped
public class AthletesForTeam {
    @Inject
    private TeamDAO teamDAO;

    @Inject
    private AthleteDAO athleteDAO;

    private Team team;
    private Athlete athleteToCreate = new Athlete();

    @PostConstruct
    public void init() {
        Map<String, String> params = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap();
        String teamIdText = params.get("teamId");
        if (teamIdText != null) {
            try {
                Integer teamId = Integer.parseInt(teamIdText);
                this.team = teamDAO.findOneWithAthletes(teamId);
                if (this.team == null) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                    "Komanda nerasta.",
                                    null));
                }
            } catch (NumberFormatException e) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                "Neteisingas komandos ID.",
                                null));
            }
        }
    }

    @Transactional
    public String createAthlete() {
        if (this.team == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Komanda nerasta. Atsidarykite sportininkus per komandu puslapi.",
                            null));
            return null;
        }
        athleteToCreate.setTeam(this.team);
        try {
            athleteDAO.persist(athleteToCreate);
        } catch (PersistenceException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Nepavyko prideti sportininko. Patikrinkite ivestus duomenis.",
                            null));
            return null;
        }
        return "athletes?faces-redirect=true&teamId=" + this.team.getId();
    }

    public Team getTeam() {
        return team;
    }

    public Athlete getAthleteToCreate() {
        return athleteToCreate;
    }

    public void setAthleteToCreate(Athlete athleteToCreate) {
        this.athleteToCreate = athleteToCreate;
    }
}
