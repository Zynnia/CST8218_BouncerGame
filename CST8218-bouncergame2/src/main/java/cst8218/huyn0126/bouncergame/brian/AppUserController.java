package cst8218.huyn0126.bouncergame.brian;

import cst8218.huyn0126.bouncergame.brian.ejb.AppUserFacade;
import cst8218.huyn0126.bouncergame.brian.entity.AppUser;
import cst8218.huyn0126.bouncergame.brian.util.JsfUtil;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

/**
 *
 * @author Mohammadreza Amiri Assignment 2
 *
 * Backing bean for the JSF pages in /appuser, where an AdmGroup user manages
 * the accounts that can log in to the Bouncer game. Holds the account
 * currently being viewed/edited and passes all database work to the
 * AppUserFacade EJB. Only AdmGroup can open these pages (see web.xml).
 */
@Named("appUserController")
@SessionScoped
public class AppUserController implements Serializable {

    private static final long serialVersionUID = 1L;

    //Group names offered in the drop-down on the Create and Edit pages.
    //They must match the role names in web.xml and glassfish-web.xml.
    private static final String[] GROUPS = {"AdmGroup", "JSFGroup", "APIGroup"};

    @EJB
    private AppUserFacade facade;

    //The account shown on the View/Edit/Create page
    private AppUser current;

    //Cached list for the List page; null means "reload from database"
    private List<AppUser> items;

    /**
     * Get the selected account, creating an empty one if needed.
     * @return the account shown on the current page
     */
    public AppUser getSelected() {
        if (current == null) {
            current = new AppUser();
        }
        return current;
    }

    /**
     * Get all accounts, loaded once per visit to the List page.
     * @return every AppUser in the database
     */
    public List<AppUser> getItems() {
        if (items == null) {
            items = facade.findAll();
        }
        return items;
    }

    /**
     * Get the group names for the drop-down.
     * @return the groups a user can belong to
     */
    public String[] getGroups() {
        return GROUPS;
    }

    /**
     * Navigates to the List page with fresh data.
     *
     * Uses a redirect, not a forward. Security constraints in web.xml are
     * only checked on the URL the browser asks for, and a forward from
     * index.xhtml would show the AdmGroup-only list to any JSFGroup user.
     * With faces-redirect the browser requests /faces/appuser/List.xhtml
     * itself, so non-admins get 403 Forbidden.
     *
     * Messages are kept in the flash so "User was successfully deleted"
     * still shows after the redirect from destroy().
     *
     * @return outcome of the List page, as a redirect
     */
    public String prepareList() {
        items = null;
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
        return "/appuser/List?faces-redirect=true";
    }

    /**
     * Selects the given account and opens the View page.
     * @param user the account to show
     * @return outcome of the View page
     */
    public String prepareView(AppUser user) {
        current = user;
        return "View";
    }

    /**
     * Starts a new, empty account and opens the Create page.
     * @return outcome of the Create page
     */
    public String prepareCreate() {
        current = new AppUser();
        return "Create";
    }

    /**
     * Selects the given account and opens the Edit page.
     * @param user the account to edit
     * @return outcome of the Edit page
     */
    public String prepareEdit(AppUser user) {
        current = user;
        return "Edit";
    }

    /**
     * Saves a new account. The password was already hashed by its setter.
     * @return outcome of a fresh Create page, or null to stay on this page
     */
    public String create() {
        if (facade.useridTaken(current.getUserid(), null)) {
            JsfUtil.addErrorMessage(bundle("AppUserUseridTaken"));
            return null;
        }
        try {
            facade.create(current);
            items = null; // list changed, reload next time
            JsfUtil.addSuccessMessage(bundle("AppUserCreated"));
            return prepareCreate();
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, bundle("PersistenceErrorOccured"));
            return null;
        }
    }

    /**
     * Saves changes to the selected account. If the password box was left
     * empty, the setter ignored it, so the old password entry is kept.
     * @return outcome of the View page, or null to stay on this page
     */
    public String update() {
        if (facade.useridTaken(current.getUserid(), current.getId())) {
            JsfUtil.addErrorMessage(bundle("AppUserUseridTaken"));
            return null;
        }
        try {
            facade.edit(current);
            items = null; // list changed, reload next time
            JsfUtil.addSuccessMessage(bundle("AppUserUpdated"));
            return "View";
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, bundle("PersistenceErrorOccured"));
            return null;
        }
    }

    /**
     * Deletes the given account and returns to the List page.
     * @param user the account to delete
     * @return outcome of the List page
     */
    public String destroy(AppUser user) {
        try {
            facade.remove(user);
            JsfUtil.addSuccessMessage(bundle("AppUserDeleted"));
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, bundle("PersistenceErrorOccured"));
        }
        current = null;
        return prepareList();
    }

    /**
     * Looks up a message in the bundle registered as "bundle" in
     * faces-config.xml. Getting it through JSF (instead of
     * ResourceBundle.getBundle) uses the current page's locale, so the
     * messages follow the language picked by the user.
     * @param key the key in Bundle.properties
     * @return the message text
     */
    private static String bundle(String key) {
        FacesContext context = FacesContext.getCurrentInstance();
        return context.getApplication().getResourceBundle(context, "bundle").getString(key);
    }
}
