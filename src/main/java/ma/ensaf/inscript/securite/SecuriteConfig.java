package ma.ensaf.inscript.securite;

import jakarta.annotation.security.DeclareRoles;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.BasicAuthenticationMechanismDefinition;
import jakarta.security.enterprise.identitystore.InMemoryIdentityStoreDefinition;
import jakarta.security.enterprise.identitystore.InMemoryIdentityStoreDefinition.Credentials;

/**
 * Jakarta Security : c'est le SERVEUR qui authentifie. Mécanisme : HTTP Basic (fenêtre du navigateur, ou
 * en-tête Authorization pour curl). Comptes : l'admin et les quatre étudiants (identifiant = CNE).
 * Un « groupe » du magasin d'identités devient un rôle de web.xml / @RolesAllowed (voir glassfish-web.xml).
 */
@BasicAuthenticationMechanismDefinition(realmName = "Inscript'ENSA")
@InMemoryIdentityStoreDefinition({
        @Credentials(callerName = "admin",      password = "admin2026",   groups = "admin"),
        @Credentials(callerName = "D130000101", password = "salma2026",   groups = "etudiant"),
        @Credentials(callerName = "D130000102", password = "ahmed2026",   groups = "etudiant"),
        @Credentials(callerName = "D130000103", password = "youssef2026", groups = "etudiant"),
        @Credentials(callerName = "D130000104", password = "hajar2026",   groups = "etudiant")
})
@DeclareRoles({ "admin", "etudiant" })
@ApplicationScoped
public class SecuriteConfig {
}
