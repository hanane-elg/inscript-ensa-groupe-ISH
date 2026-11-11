package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Module;

/** Situation 3 : le dossier de l'étudiant connecté (protégé par AuthFilter, situation 4). */
@WebServlet("/etudiant/dossier")
public class DossierServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Etudiant etudiant = Page.donnees(request).etudiant((String) session.getAttribute("cne"));
        List<Module> inscriptions = Page.donnees(request).inscriptionsDe(etudiant.getCne());

        PrintWriter out = Page.debut(request, response,
                "Dossier de " + etudiant.getPrenom() + " " + etudiant.getNom());
        afficherMessage(session, out);
        out.println("<p>CNE " + Html.echapper(etudiant.getCne()) + ", filière " + etudiant.getFiliere() + "</p>");
        out.println("<h2>Inscriptions (" + inscriptions.size() + ")</h2><ul>");
        for (Module m : inscriptions) {
            out.println("<li>" + Html.echapper(m.getCode() + " - " + m.getIntitule()) + " (S" + m.getSemestre() + ")</li>");
        }
        out.println("</ul>");
        List<?> panier = (List<?>) session.getAttribute("panier");
        out.println("<p>Panier : " + (panier == null ? 0 : panier.size()) + " module(s). "
                + "Étudiants connectés : " + getServletContext().getAttribute("connectes") + "</p>");
        out.println("<p><small>Session " + Html.echapper(session.getId()) + ", expire après "
                + session.getMaxInactiveInterval() + " s d'inactivité</small></p>");
        Page.fin(request, response);
    }

    /** Un message « flash » : déposé avant une redirection, affiché une fois, puis effacé. */
    static void afficherMessage(HttpSession session, PrintWriter out) {
        String message = (String) session.getAttribute("flash");
        if (message != null) {
            out.println("<p><strong>" + Html.echapper(message) + "</strong></p>");
            session.removeAttribute("flash");
        }
    }
}
