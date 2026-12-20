package ma.ensaf.inscript.web;

import java.io.IOException;

import jakarta.ejb.EJBException;
import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Petits services communs aux contrôleurs. Les DAO et le service arrivent par @Inject, plus par le contexte. */
final class App {

    private App() {
    }

    static boolean filiereExiste(String filiere) {
        return "GI".equals(filiere) || "GM".equals(filiere);
    }

    static void vue(HttpServletRequest request, HttpServletResponse response, String titre, String vue)
            throws ServletException, IOException {
        request.setAttribute("titre", titre);
        request.getRequestDispatcher("/WEB-INF/vues/" + vue).forward(request, response);
    }

    /** Message « flash » : lu dans la session, donné à la vue pour cette requête, puis effacé. */
    static void flash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("flash") != null) {
            request.setAttribute("flash", session.getAttribute("flash"));
            session.removeAttribute("flash");
        }
    }

    /**
     * Le perdant d'une course (@Version) reçoit une OptimisticLockException, que le conteneur enveloppe
     * dans une EJBException : on remonte la chaîne des causes pour la retrouver.
     */
    static boolean conflitDeVersion(EJBException e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof OptimisticLockException) {
                return true;
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return false;
    }
}
