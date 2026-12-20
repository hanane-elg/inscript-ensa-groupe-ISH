package ma.ensaf.inscript.rest;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

/** Fabrique d'erreurs JSON pour les ressources. */
final class Reponses {

    private Reponses() {
    }

    static WebApplicationException erreur(int statut, String message) {
        return new WebApplicationException(Response.status(statut)
                .type(MediaType.APPLICATION_JSON)
                .entity(new Erreur(message))
                .build());
    }

    /** Le CNE (ou "admin") de l'appelant, null s'il est anonyme. */
    static String appelant(SecurityContext securite) {
        return securite.getUserPrincipal() == null ? null : securite.getUserPrincipal().getName();
    }
}
