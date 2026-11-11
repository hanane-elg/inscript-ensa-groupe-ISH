package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Module;

/**
 * Situation 4 : page d'administration (protégée par AdminFilter).
 *   /admin/inscrits              un tableau de bord : inscrits par module, mode maintenance
 *   /admin/inscrits?code=M231    la liste des inscrits à un module
 */
@WebServlet("/admin/inscrits")
public class InscritsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = Page.donnees(request);
        String code = request.getParameter("code");
        if (code == null) {
            tableauDeBord(request, response, donnees);
            return;
        }
        Module m = donnees.module(code);
        if (m == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
            return;
        }
        List<Etudiant> inscrits = donnees.inscritsA(code);
        PrintWriter out = Page.debut(request, response, "Inscrits à " + m.getCode() + " (" + inscrits.size() + ")");
        out.println("<ul>");
        for (Etudiant e : inscrits) {
            out.println("<li>" + Html.echapper(e.getCne() + " - " + e.getNom() + " " + e.getPrenom()) + "</li>");
        }
        out.println("</ul><p>Places restantes : " + m.getPlaces() + "</p>");
        Page.fin(request, response);
    }

    private void tableauDeBord(HttpServletRequest request, HttpServletResponse response, Donnees donnees)
            throws ServletException, IOException {
        String ctx = request.getContextPath();
        boolean maintenance = Boolean.TRUE.equals(getServletContext().getAttribute("maintenance"));
        PrintWriter out = Page.debut(request, response, "Administration");
        out.println("<table border='1' cellpadding='6'><tr><th>Module</th><th>Inscrits</th><th>Places restantes</th></tr>");
        for (Module m : donnees.modules()) {
            out.println("<tr><td><a href='" + ctx + "/admin/inscrits?code=" + Html.echapper(m.getCode()) + "'>"
                    + Html.echapper(m.getCode()) + "</a></td><td>" + donnees.inscritsA(m.getCode()).size()
                    + "</td><td>" + m.getPlaces() + "</td></tr>");
        }
        out.println("</table>");
        out.println("<form method='post' action='" + ctx + "/admin/maintenance'><p>Maintenance : "
                + (maintenance ? "activée" : "désactivée")
                + " <button>" + (maintenance ? "Désactiver" : "Activer") + "</button></p></form>");
        Page.fin(request, response);
    }
}
