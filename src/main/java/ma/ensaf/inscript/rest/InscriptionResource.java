package ma.ensaf.inscript.rest;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import ma.ensaf.inscript.service.InscriptionService;

/** /api/inscriptions. Les refus métier (InscriptionException) deviennent des 409 par InscriptionExceptionMapper. */
@Path("/inscriptions")
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class InscriptionResource {

    @Inject
    private InscriptionService service;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response creer(DemandeInscription demande, @Context SecurityContext securite) {
        if (demande == null || demande.cne() == null || demande.code() == null) {
            throw Reponses.erreur(400, "Il faut un cne et un code");
        }
        // R6 : l'étudiant s'inscrit pour lui-même, pas pour un autre
        if (!demande.cne().equals(Reponses.appelant(securite))) {
            throw Reponses.erreur(403, "Accès refusé : vous ne pouvez inscrire que vous-même");
        }
        service.inscrire(demande.cne(), demande.code());               // aucun try/catch : le mapper traduit
        return Response.status(Response.Status.CREATED).entity(demande).build();
    }

    /** R5 : @RolesAllowed("admin") sur service.desinscrire ; un refus lève EJBAccessException -> AccesRefuseMapper (403). */
    @DELETE
    @Path("{cne}/{code}")
    public Response annuler(@PathParam("cne") String cne, @PathParam("code") String code) {
        if (!service.desinscrire(cne, code)) {
            throw Reponses.erreur(404, "Aucune inscription de " + cne + " à " + code);
        }
        return Response.noContent().build();
    }
}
