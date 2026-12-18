package ma.ensaf.inscript.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Le message « flash » : déposé en session avant une redirection, affiché une fois, puis effacé. */
public final class Flash {

    private Flash() {
    }

    /** Déplace le message de la session vers un attribut de requête "flash", lu par la vue. */
    public static void transferer(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object message = session.getAttribute("flash");
            if (message != null) {
                request.setAttribute("flash", message);
                session.removeAttribute("flash");
            }
        }
    }
}
