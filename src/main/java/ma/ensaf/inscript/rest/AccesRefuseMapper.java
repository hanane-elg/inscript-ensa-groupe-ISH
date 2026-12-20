package ma.ensaf.inscript.rest;

import jakarta.ejb.EJBAccessException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** @RolesAllowed refusé par le conteneur EJB (EJBAccessException) -> 403 en JSON. */
@Provider
public class AccesRefuseMapper implements ExceptionMapper<EJBAccessException> {

    @Override
    public Response toResponse(EJBAccessException e) {
        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(new Erreur("Accès refusé : action réservée à un administrateur"))
                .build();
    }
}
