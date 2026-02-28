package lt.vu.persistence;

import lt.vu.entities.Athlete;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;

@ApplicationScoped
public class AthleteDAO {
    @Inject
    private EntityManager em;

    public void persist(Athlete athlete) {
        em.persist(athlete);
    }

    public Athlete findOne(Integer id) {
        return em.find(Athlete.class, id);
    }
}
