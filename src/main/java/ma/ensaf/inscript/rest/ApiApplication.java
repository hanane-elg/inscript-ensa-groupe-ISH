package ma.ensaf.inscript.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/** Active Jakarta REST sous /inscript/api. Sans cette classe, toutes les URL /api/... répondent 404. */
@ApplicationPath("/api")
public class ApiApplication extends Application {
}
