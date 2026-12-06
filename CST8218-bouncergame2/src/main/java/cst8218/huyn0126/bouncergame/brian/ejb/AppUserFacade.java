package cst8218.huyn0126.bouncergame.brian.ejb;

import cst8218.huyn0126.bouncergame.brian.entity.AppUser;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

/**
 *
 * @author Mohammadreza Amiri Assignment 2
 *
 * AppUserFacade is responsible for reading and writing AppUser rows.
 * Extends AbstractFacade, like BouncerFacade, and uses the same persistence
 * unit, so the APPUSER table is in the same database as the Bouncer table.
 * Each public method runs in its own container-managed transaction.
 */
@Stateless
public class AppUserFacade extends AbstractFacade<AppUser> {

    //Entity manager for bouncer_persistence_unit, injected by the container
    @PersistenceContext(unitName = "bouncer_persistence_unit")
    private EntityManager em;

    /**
     * Gives AbstractFacade the entity manager it uses for the CRUD methods.
     * @return the entity manager for bouncer_persistence_unit
     */
    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    /**
     * Tells AbstractFacade that this facade works with AppUser entities.
     */
    public AppUserFacade() {
        super(AppUser.class);
    }

    /**
     * Checks whether a user ID is already used by a different account, so
     * two accounts can never share a login name.
     *
     * @param userid    the user ID to look for
     * @param excludeId id of the account being edited (null when creating)
     * @return true if another account already uses this user ID
     */
    public boolean useridTaken(String userid, Long excludeId) {
        // some databases (e.g. Derby) reject "? IS NULL", so fetch the
        // matching ids and compare them in Java instead
        List<Long> ids = em.createQuery(
                "SELECT u.id FROM AppUser u WHERE u.userid = :userid", Long.class)
                .setParameter("userid", userid)
                .getResultList();
        return ids.stream().anyMatch(id -> !id.equals(excludeId));
    }

    /**
     * Counts the accounts in the given security group. Used at startup to
     * check whether at least one administrator exists.
     *
     * @param groupname the group to count, e.g. AdmGroup
     * @return the number of accounts in that group
     */
    public long countByGroup(String groupname) {
        return em.createQuery(
                "SELECT COUNT(u) FROM AppUser u WHERE u.groupname = :groupname", Long.class)
                .setParameter("groupname", groupname)
                .getSingleResult();
    }
}
