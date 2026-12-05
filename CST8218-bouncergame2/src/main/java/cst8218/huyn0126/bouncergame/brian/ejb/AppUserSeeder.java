package cst8218.huyn0126.bouncergame.brian.ejb;

import cst8218.huyn0126.bouncergame.brian.entity.AppUser;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import java.util.logging.Logger;

/**
 *
 * @author Brian Student ID: 041165733 Assignment 2
 *
 * Creates the first administrator account when the application starts.
 *
 * Every JSF page, including the AppUser pages, needs a logged-in user (see
 * web.xml), and accounts are created on the AppUser pages. A new, empty
 * APPUSER table would therefore leave no one able to log in. Lab 4 says to
 * "create a user in the Admin group"; this class does that automatically.
 *
 * If no account in AdmGroup exists, one is created with the user ID and
 * password below. The password goes through AppUser.setPassword, so it is
 * stored hashed and salted like any other account. If an AdmGroup account
 * already exists, nothing is changed.
 *
 * After logging in for the first time, create your own AdmGroup account on
 * the AppUser pages (or edit this one) and change the password.
 */
@Singleton
@Startup
public class AppUserSeeder {

    private static final Logger LOG = Logger.getLogger(AppUserSeeder.class.getName());

    //Group that can manage accounts; must match the role name in web.xml
    private static final String ADMIN_GROUP = "AdmGroup";

    //Starting administrator login, for local development and testing only
    private static final String DEFAULT_ADMIN_USERID = "admin";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin";

    @EJB
    private AppUserFacade appUserFacade;

    /**
     * Runs once at startup and creates the default administrator if no
     * account in AdmGroup exists yet.
     */
    @PostConstruct
    public void seedAdmin() {
        if (appUserFacade.countByGroup(ADMIN_GROUP) > 0) {
            return; // an administrator already exists, leave the table alone
        }
        // the user ID is unique, so do not add a second "admin" row if one
        // exists in another group; log it so the problem can be fixed instead
        if (appUserFacade.useridTaken(DEFAULT_ADMIN_USERID, null)) {
            LOG.warning("No AdmGroup account exists, and the user ID '" + DEFAULT_ADMIN_USERID
                    + "' is already used by another group. Move it to AdmGroup in the database.");
            return;
        }
        AppUser admin = new AppUser();
        admin.setUserid(DEFAULT_ADMIN_USERID);
        admin.setPassword(DEFAULT_ADMIN_PASSWORD); // hashed by the setter
        admin.setGroupname(ADMIN_GROUP);
        appUserFacade.create(admin);
        LOG.info("Created the default AdmGroup account '" + DEFAULT_ADMIN_USERID + "'.");
    }
}
