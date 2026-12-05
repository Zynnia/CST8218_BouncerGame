package cst8218.huyn0126.bouncergame.brian;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.Locale;


/**
 *
 * @author Brian Student ID: 041165733 Assignment 2
 *
 * Backing bean for the language selector. Stores the locale chosen by the
 * user for the length of their session, so every JSF page that wraps its
 * content in f:view locale="#{localeBean.locale}" is displayed in that
 * language. The supported languages are listed in faces-config.xml.
 */
@Named("localeBean")
@SessionScoped
public class LocaleBean implements Serializable {

    //Locale currently used to display the JSF pages for this user
    private Locale locale;

    /**
     * Sets the starting locale when the bean is first created for a session.
     * Asks the ViewHandler to pick the best match between the browser's
     * language and the supported locales in faces-config.xml (falling back
     * to the default locale). This does not use the view root, because the
     * bean can be created while the first page's view is still being built,
     * when the view root is not available yet.
     */
    @PostConstruct
    public void init() {
        FacesContext context = FacesContext.getCurrentInstance();
        locale = context.getApplication().getViewHandler().calculateLocale(context);
    }

    /**
     * Get the locale used by f:view to display the pages.
     * @return the current locale
     */
    public Locale getLocale() { return locale; }

    /**
     * Get the language code of the current locale, used as the selected
     * value of the language drop-down.
     * @return the language code, e.g. "en" or "fr"
     */
    public String getLanguage() {
        return locale.getLanguage();
    }

    /**
     * Changes the locale to the language picked in the drop-down. Also updates
     * the current view so the page switches language right away instead of
     * on the next page load.
     * @param language the language code picked, e.g. "en" or "fr"
     */
    public void setLanguage(String language) {
        locale = Locale.forLanguageTag(language);
        FacesContext.getCurrentInstance().getViewRoot().setLocale(locale);
    }
}
