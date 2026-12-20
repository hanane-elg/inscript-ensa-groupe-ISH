package ma.ensaf.inscript.rest;

import jakarta.json.bind.JsonbException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Un corps JSON mal formé (ou un champ du mauvais type) donne 400 en JSON, pas une page d'erreur 500. */
@Provider
public class JsonInvalideMapper implements ExceptionMapper<JsonbException> {

    @Override
    public Response toResponse(JsonbException e) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(new Erreur("JSON invalide"))
                .build();
    }
}
