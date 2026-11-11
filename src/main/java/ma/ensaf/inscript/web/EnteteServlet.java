package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Situation 2 : l'en-tête commun, inclus au début de chaque page. Jamais appelé directement. */
@WebServlet("/fragments/entete")
public class EnteteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getDispatcherType() != DispatcherType.INCLUDE) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);   // un fragment n'est pas une page
            return;
        }
        String titre = (String) request.getAttribute("titre");
        String ctx = request.getContextPath();
        HttpSession session = request.getSession(false);              // false : ne pas en créer une
        String cne = session == null ? null : (String) session.getAttribute("cne");
        boolean admin = session != null && "admin".equals(session.getAttribute("role"));

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang='fr'><head><meta charset='UTF-8'>");
        out.println("<title>" + Html.echapper(titre) + " - Inscript'ENSA</title></head><body>");
        out.println("<nav><a href='" + ctx + "/modules'>Catalogue</a>");
        out.println(" | <form style='display:inline' action='" + ctx + "/recherche'>"
                + "<input name='q' placeholder='Code ou intitulé'> <button>Rechercher</button></form>");
        if (cne != null) {
            out.println(" | <a href='" + ctx + "/etudiant/dossier'>Mon dossier</a>");
            out.println(" | <a href='" + ctx + "/etudiant/panier'>Mon panier</a>");
        }
        if (admin) {
            out.println(" | <a href='" + ctx + "/admin/inscrits'>Administration</a>");
            out.println(" | <a href='" + ctx + "/admin/modules/nouveau'>Nouveau module</a>");
        }
        if (cne != null || admin) {
            out.println(" | <form style='display:inline' method='post' action='" + ctx + "/deconnexion'>"
                    + "<button>Déconnexion (" + Html.echapper(admin ? "admin" : cne) + ")</button></form>");
        } else {
            out.println(" | <a href='" + ctx + "/connexion'>Connexion</a>");
        }
        out.println("</nav>");
        out.println("<h1>" + Html.echapper(titre) + "</h1>");
    }

    /** Une page produite pendant un POST inclut aussi l'en-tête : include appelle alors doPost. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
