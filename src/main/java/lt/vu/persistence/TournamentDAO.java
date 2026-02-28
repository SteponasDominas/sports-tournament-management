package lt.vu.persistence;

import lt.vu.entities.Tournament;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import java.util.List;

@ApplicationScoped
public class TournamentDAO {
    @Inject
    private EntityManager em;

    public List<Tournament> loadAll() {
        return em.createNamedQuery("Tournament.findAll", Tournament.class).getResultList();
    }

    public List<Tournament> loadAllWithTeams() {
        return em.createQuery(
                        "select distinct t from Tournament t left join fetch t.teams order by t.id",
                        Tournament.class
                )
                .getResultList();
    }

    public Tournament findOneWithTeams(Integer id) {
        try {
            return em.createQuery(
                            "select distinct t from Tournament t left join fetch t.teams where t.id = :id",
                            Tournament.class
                    )
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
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
