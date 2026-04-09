package lt.vu.usecases;

import lt.vu.mybatis.dao.TournamentMapper;
import lt.vu.mybatis.model.TournamentMyBatis;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.transaction.Transactional;
import java.util.List;

@Named
@RequestScoped
public class TournamentsMyBatis {
    @Inject
    private TournamentMapper tournamentMapper;

    private List<TournamentMyBatis> allTournaments;
    private TournamentMyBatis tournamentToCreate = new TournamentMyBatis();
    private TournamentMyBatis tournamentToUpdate = new TournamentMyBatis();

    @PostConstruct
    public void init() {
        this.allTournaments = tournamentMapper.selectAll();
    }

    @Transactional
    public String createTournament() {
        if (tournamentToCreate.getTitle() != null
                && tournamentMapper.selectByTitle(tournamentToCreate.getTitle().trim()) != null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "MyBatis: toks turnyras jau egzistuoja.",
                            null));
            return null;
        }
        try {
            tournamentMapper.insert(tournamentToCreate);
        } catch (RuntimeException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "MyBatis insert nepavyko. Patikrinkite duomenis.",
                            null));
            return null;
        }
        return "/myBatis/tournaments?faces-redirect=true";
    }

    @Transactional
    public String updateTournament() {
        try {
            int updatedRows = tournamentMapper.updateByPrimaryKey(tournamentToUpdate);
            if (updatedRows == 0) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                "MyBatis update nepavyko. Turnyras su tokiu ID nerastas.",
                                null));
                return null;
            }
        } catch (RuntimeException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "MyBatis update nepavyko. Patikrinkite ID ir pavadinima.",
                            null));
            return null;
        }
        return "/myBatis/tournaments?faces-redirect=true";
    }

    public List<TournamentMyBatis> getAllTournaments() {
        return allTournaments;
    }

    public TournamentMyBatis getTournamentToCreate() {
        return tournamentToCreate;
    }

    public void setTournamentToCreate(TournamentMyBatis tournamentToCreate) {
        this.tournamentToCreate = tournamentToCreate;
    }

    public TournamentMyBatis getTournamentToUpdate() {
        return tournamentToUpdate;
    }

    public void setTournamentToUpdate(TournamentMyBatis tournamentToUpdate) {
        this.tournamentToUpdate = tournamentToUpdate;
    }
}
