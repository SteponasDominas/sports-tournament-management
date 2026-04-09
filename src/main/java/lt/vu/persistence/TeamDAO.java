package lt.vu.persistence;

import lt.vu.entities.Team;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import java.util.List;

@ApplicationScoped
public class TeamDAO {
    @Inject
    private EntityManager em;

    public List<Team> loadAll() {
        return em.createQuery(
                        "select t from Team t order by t.id",
                        Team.class
                )
                .getResultList();
    }

    public Team findOneWithAthletes(Integer id) {
        try {
            return em.createQuery(
                            "select t from Team t left join fetch t.athletes where t.id = :id",
                            Team.class
                    )
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public void persist(Team team) {
        em.persist(team);
    }

    public List<Team> findByIds(List<Integer> ids) {
        return em.createQuery("select t from Team t where t.id in :ids", Team.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    public boolean existsByName(String name) {
        Long count = em.createQuery(
                        "select count(t) from Team t where lower(t.name) = lower(:name)",
                        Long.class
                )
                .setParameter("name", name)
                .getSingleResult();
        return count != null && count > 0;
    }
}
