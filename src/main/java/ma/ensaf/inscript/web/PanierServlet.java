package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.InscriptionRefusee;
import ma.ensaf.inscript.model.Module;

/**
 * Situation 3 : le panier d'inscription, gardé dans la session entre les requêtes.
 *   POST action=ajouter&code=M231    POST action=retirer&code=M231    POST action=valider
 * Chaque POST se termine par une redirection (Post/Redirect/Get).
 * Situation 5 : chargée au démarrage (loadOnStartup), init() et destroy() tracés dans la console.
 */
@WebServlet(urlPatterns = "/etudiant/panier", loadOnStartup = 1)
public class PanierServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    public void init() throws ServletException {
        System.out.println(">>> PanierServlet.init()");
    }

    @Override
    public void destroy() {
        System.out.println(">>> PanierServlet.destroy()");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        List<String> panier = panier(session);
        Donnees donnees = Page.donnees(request);
        String action = request.getContextPath() + "/etudiant/panier";

        PrintWriter out = Page.debut(request, response, "Mon panier");
        DossierServlet.afficherMessage(session, out);
        if (panier.isEmpty()) {
            out.println("<p>Panier vide : ajoutez des modules depuis le <a href='"
                    + request.getContextPath() + "/modules'>catalogue</a>.</p>");
        } else {
            out.println("<ul>");
            for (String code : panier) {
                Module m = donnees.module(code);
                out.println("<li>" + Html.echapper(code + " - " + m.getIntitule())
                        + " <form style='display:inline' method='post' action='" + action + "'>"
                        + "<input type='hidden' name='action' value='retirer'>"
                        + "<input type='hidden' name='code' value='" + Html.echapper(code) + "'>"
                        + "<button>Retirer</button></form></li>");
            }
            out.println("</ul>");
            out.println("<form method='post' action='" + action + "'>"
                    + "<input type='hidden' name='action' value='valider'><button>Valider mes inscriptions</button></form>");
        }
        Page.fin(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        List<String> panier = panier(session);
        String action = request.getParameter("action");
        String code = request.getParameter("code");
        Donnees donnees = Page.donnees(request);

        if ("ajouter".equals(action)) {
            if (donnees.module(code) == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Module inconnu : " + code);
                return;
            }
            if (!panier.contains(code)) {
                panier.add(code);
            }
            session.setAttribute("flash", code + " ajouté au panier");
        } else if ("retirer".equals(action)) {
            panier.remove(code);
            session.setAttribute("flash", code + " retiré du panier");
        } else if ("valider".equals(action)) {
            valider(session, panier, donnees);
            response.sendRedirect(request.getContextPath() + "/etudiant/dossier");
            return;
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue : " + action);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/etudiant/panier");
    }

    /** Inscrit l'étudiant à chaque module du panier ; un refus n'empêche pas les autres. */
    private static void valider(HttpSession session, List<String> panier, Donnees donnees) {
        String cne = (String) session.getAttribute("cne");
        List<String> refus = new ArrayList<>();
        int acceptees = 0;
        for (String code : panier) {
            try {
                donnees.inscrire(cne, code);
                acceptees++;
            } catch (InscriptionRefusee e) {
                refus.add(e.getMessage());
            }
        }
        panier.clear();
        session.setAttribute("flash", acceptees + " inscription(s) validée(s)"
                + (refus.isEmpty() ? "" : ". Refusées : " + String.join(" ; ", refus)));
    }

    @SuppressWarnings("unchecked")
    private static List<String> panier(HttpSession session) {
        List<String> panier = (List<String>) session.getAttribute("panier");
        if (panier == null) {
            panier = new ArrayList<>();
            session.setAttribute("panier", panier);
        }
        return panier;
    }
}
