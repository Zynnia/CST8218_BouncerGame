package cst8218.huyn0126.bouncergame.brian;

import jakarta.annotation.security.DeclareRoles;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import jakarta.security.enterprise.authentication.mechanism.http.BasicAuthenticationMechanismDefinition;
import jakarta.security.enterprise.identitystore.DatabaseIdentityStoreDefinition;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Configures Jakarta RESTful Web Services for the application.
 * @author Juneau
 *
 * Assignment 2 - Mohammadreza Amiri: also sets up how users log in.
 *
 * BasicAuthenticationMechanismDefinition: users log in with HTTP Basic
 * authentication. A browser shows a login box; a REST client sends an
 * Authorization header.
 *
 * DatabaseIdentityStoreDefinition: checks the user name and password against
 * the APPUSER table (see entity/AppUser). The data source must be the same one
 * used by bouncer_persistence_unit in persistence.xml, because that is where
 * the APPUSER table is created. The stored password is a PBKDF2 hash made by
 * AppUser.setPassword, so hashAlgorithm is Pbkdf2PasswordHash with its default
 * settings (the same ones the setter uses). The GROUPNAME column gives the
 * user's group, which is used as the role name in web.xml.
 *
 * DeclareRoles: the three groups used by the security constraints in web.xml.
 *   AdmGroup - JSF pages, RESTful resources and the AppUser pages
 *   JSFGroup - JSF pages only
 *   APIGroup - RESTful resources only
 * Users in any other group (or not logged in) cannot use either.
 *
 * The class is a named, application scoped CDI bean so the security
 * annotations above are found when the application starts.
 */
@BasicAuthenticationMechanismDefinition(realmName = "bouncerGame")
@DatabaseIdentityStoreDefinition(
        dataSourceLookup = "java:app/bouncerGameDB",
        callerQuery = "select password from APPUSER where userid = ?",
        groupsQuery = "select groupname from APPUSER where userid = ?",
        hashAlgorithm = Pbkdf2PasswordHash.class
)
@DeclareRoles({"AdmGroup", "JSFGroup", "APIGroup"})
@Named
@ApplicationScoped
@ApplicationPath("resources")
public class JakartaRestConfiguration extends Application {

}
