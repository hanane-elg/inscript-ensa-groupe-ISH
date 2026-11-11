package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Module;

/**
 * Situation 1 : une servlet, deux formes d'URL.
 *   /inscript/modules              la liste (paramètre facultatif ?filiere=GI)
 *   /inscript/modules/M231         le détail d'un module (le code est dans getPathInfo())
 * Situation 3 : la filière choisie est retenue dans un cookie.
 */
@WebServlet({"/modules", "/modules/*"})
public class ModulesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();          // null pour /modules, "/M231" pour /modules/M231
        if (pathInfo == null || pathInfo.equals("/")) {
            lister(request, response);
        } else {
            detailler(pathInfo.substring(1), request, response);
        }
    }

    private void lister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = Page.donnees(request);
        String filiere = request.getParameter("filiere");
        if (filiere == null) {
            filiere = lireCookie(request, "derniereFiliere");            // situation 3
        } else if (filiere.equals("toutes")) {
            filiere = null;
            ecrireCookie(response, "derniereFiliere", "", 0);            // 0 : supprimer le cookie
        } else if (donnees.filiereExiste(filiere)) {
            ecrireCookie(response, "derniereFiliere", filiere, 30 * 24 * 3600);
        }
        if (filiere != null && !donnees.filiereExiste(filiere)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Filière inconnue : " + filiere);
            return;
        }
        List<Module> modules = filiere == null ? donnees.modules() : donnees.modulesDe(filiere);

        PrintWriter out = Page.debut(request, response,
                filiere == null ? "Catalogue des modules" : "Catalogue des modules " + filiere);
        String message = (String) request.getAttribute("message");      // déposé par RechercheServlet
        if (message != null) {
            out.println("<p><strong>" + Html.echapper(message) + "</strong></p>");
        }
        String liste = request.getContextPath() + "/modules?filiere=";
        out.println("<p>Filière : <a href='" + liste + "GI'>GI</a> | <a href='" + liste + "GM'>GM</a>"
                + " | <a href='" + liste + "toutes'>toutes</a></p>");
        out.println("<table border='1' cellpadding='6'>");
        out.println("<tr><th>Code</th><th>Intitulé</th><th>Filière</th><th>Semestre</th><th>Places</th></tr>");
        for (Module m : modules) {
            out.println("<tr><td><a href='" + request.getContextPath() + "/modules/" + Html.echapper(m.getCode()) + "'>"
                    + Html.echapper(m.getCode()) + "</a></td>"
                    + "<td>" + Html.echapper(m.getIntitule()) + "</td>"
                    + "<td>" + m.getFiliere() + "</td><td>S" + m.getSemestre() + "</td>"
                    + "<td>" + (m.isComplet() ? "complet" : m.getPlaces()) + "</td></tr>");
        }
        out.println("</table>");
        Page.fin(request, response);
    }

    private void detailler(String code, HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Module m = Page.donnees(request).module(code);
        if (m == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
            return;
        }
        PrintWriter out = Page.debut(request, response, m.getCode() + " - " + m.getIntitule());
        out.println("<ul>");
        out.println("<li>Filière : " + m.getFiliere() + "</li>");
        out.println("<li>Semestre : S" + m.getSemestre() + "</li>");
        out.println("<li>Places restantes : " + m.getPlaces() + (m.isComplet() ? " (complet)" : "") + "</li>");
        out.println("</ul>");

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("cne") != null && !m.isComplet()) {   // situation 3
            out.println("<form method='post' action='" + request.getContextPath() + "/etudiant/panier'>"
                    + "<input type='hidden' name='action' value='ajouter'>"
                    + "<input type='hidden' name='code' value='" + Html.echapper(m.getCode()) + "'>"
                    + "<button>Ajouter à mon panier</button></form>");
        }
        out.println("<p><a href='" + request.getContextPath() + "/modules'>Retour au catalogue</a></p>");
        Page.fin(request, response);
    }

    private static String lireCookie(HttpServletRequest request, String nom) {
        Cookie[] cookies = request.getCookies();          // null s'il n'y a aucun cookie
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals(nom)) {
                    return c.getValue();
                }
            }
        }
        return null;
    }

    private static void ecrireCookie(HttpServletResponse response, String nom, String valeur, int secondes) {
        Cookie cookie = new Cookie(nom, valeur);
        cookie.setMaxAge(secondes);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }
}
