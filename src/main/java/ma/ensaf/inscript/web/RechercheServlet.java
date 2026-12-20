package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;

/**
 *   q vide            -> redirect vers /modules
 *   un seul résultat  -> forward vers /modules/CODE
 *   aucun résultat    -> forward vers /modules avec un message (attribut de requête)
 *   plusieurs         -> resultats.jsp
 */
@WebServlet("/recherche")
public class RechercheServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private ModuleDao moduleDao;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = request.getParameter("q");
        if (q == null || q.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/modules");
            return;
        }
        String motif = q.strip().toLowerCase();
        List<Module> trouves = moduleDao.findAll().stream()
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
        request.setAttribute("modules", trouves);
        request.setAttribute("q", q);
        App.vue(request, response, trouves.size() + " modules pour « " + q + " »", "resultats.jsp");
    }
}
