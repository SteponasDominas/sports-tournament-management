package lt.vu.persistence;

import lt.vu.entities.Tournament;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import java.util.List;

@ApplicationScoped
public class TournamentDAO {
    @Inject
    private EntityManager em;

    public List<Tournament> loadAllWithTeams() {
        return em.createQuery(
                        "select distinct t from Tournament t left join fetch t.teams order by t.id",
                        Tournament.class
                )
                .getResultList();
    }

    public void persist(Tournament tournament) {
        em.persist(tournament);
    }

    public boolean existsByTitle(String title) {
        Long count = em.createQuery(
                        "select count(t) from Tournament t where lower(t.title) = lower(:title)",
                        Long.class
                )
                .setParameter("title", title)
                .getSingleResult();
        return count != null && count > 0;
    }
}
