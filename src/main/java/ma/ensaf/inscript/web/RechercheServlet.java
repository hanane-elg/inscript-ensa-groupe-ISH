package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Module;

/**
 * Situation 2 : une servlet qui en appelle une autre.
 *   q vide            -> redirect vers /modules (le navigateur change d'URL)
 *   un seul résultat  -> forward vers /modules/CODE (même requête, l'URL ne change pas)
 *   aucun résultat    -> forward vers /modules avec un message en attribut de requête
 *   plusieurs         -> une page de résultats, avec en-tête et pied inclus
 */
@WebServlet("/recherche")
public class RechercheServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = request.getParameter("q");
        if (q == null || q.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/modules");
            return;
        }
        String motif = q.strip().toLowerCase();
        List<Module> trouves = Page.donnees(request).modules().stream()
                .filter(m -> m.getCode().toLowerCase().contains(motif)
                        || m.getIntitule().toLowerCase().contains(motif))
                .toList();

        if (trouves.size() == 1) {
            request.getRequestDispatcher("/modules/" + trouves.get(0).getCode()).forward(request, response);
            return;
        }
        if (trouves.isEmpty()) {
            request.setAttribute("message", "Aucun module ne correspond à « " + q + " »");
            request.getRequestDispatcher("/modules").forward(request, response);
            return;
        }
        PrintWriter out = Page.debut(request, response, trouves.size() + " modules pour « " + q + " »");
        out.println("<ul>");
        for (Module m : trouves) {
            out.println("<li><a href='" + request.getContextPath() + "/modules/" + Html.echapper(m.getCode()) + "'>"
                    + Html.echapper(m.getCode() + " - " + m.getIntitule()) + "</a></li>");
        }
        out.println("</ul>");
        Page.fin(request, response);
    }
}
