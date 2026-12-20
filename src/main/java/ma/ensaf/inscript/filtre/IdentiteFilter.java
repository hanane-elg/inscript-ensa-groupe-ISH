package ma.ensaf.inscript.filtre;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Le serveur a déjà authentifié l'appelant (avant ce filtre). On recopie son identité dans la session,
 * pour que les pages de la v3 (panier, dossier) et le compteur de connectés continuent de fonctionner :
 * cne pour un étudiant, role pour tous.
 */
public class IdentiteFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        String utilisateur = request.getRemoteUser();
        if (utilisateur != null) {
            HttpSession session = request.getSession();
            if (request.isUserInRole("admin")) {
                session.setAttribute("role", "admin");
            } else if (!utilisateur.equals(session.getAttribute("cne"))) {
                session.setAttribute("cne", utilisateur);        // l'identifiant d'un étudiant est son CNE
                session.setAttribute("role", "etudiant");
            }
        }
        chain.doFilter(request, res);
    }
}
