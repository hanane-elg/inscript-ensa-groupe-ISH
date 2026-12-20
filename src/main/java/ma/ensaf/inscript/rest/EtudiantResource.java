package ma.ensaf.inscript.rest;

import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import ma.ensaf.inscript.service.InscriptionService;

/** /api/etudiants/{cne}/inscriptions. */
@Path("/etudiants/{cne}/inscriptions")
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class EtudiantResource {

    @Inject
    private InscriptionService service;

    @GET
    public List<InscriptionDto> lister(@PathParam("cne") String cne, @Context SecurityContext securite) {
        // R6 : un étudiant ne voit que son propre dossier. Contrôlé AVANT l'existence du CNE :
        // sinon un étudiant pourrait deviner quels CNE existent (404 ou 403).
        if (!securite.isUserInRole("admin") && !cne.equals(Reponses.appelant(securite))) {
            throw Reponses.erreur(403, "Accès refusé : ce dossier n'est pas le vôtre");
        }
        if (service.etudiant(cne) == null) {
            throw Reponses.erreur(404, "Étudiant inconnu : " + cne);
        }
        return service.inscriptions(cne).stream().map(InscriptionDto::de).toList();
    }
}
