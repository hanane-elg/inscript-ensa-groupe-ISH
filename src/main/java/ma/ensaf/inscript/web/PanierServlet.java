package ma.ensaf.inscript.web;

import java.io.IOException;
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
 * Le panier d'inscription, gardé dans la session.
 *   POST action=ajouter&code=M231    POST action=retirer&code=M231    POST action=valider
 * Chaque POST se termine par une redirection (Post/Redirect/Get). Vue : panier.jsp.
 * Chargée au démarrage (loadOnStartup) : init() et destroy() tracés dans la console.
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
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");

        List<Module> modules = new ArrayList<>();
        for (String code : panier(session)) {
            Module m = donnees.module(code);
            if (m != null) {                                  // un module supprimé entre-temps disparaît du panier
                modules.add(m);
            }
        }
        Flash.transferer(request);
        request.setAttribute("titre", "Mon panier");
        request.setAttribute("modules", modules);
        request.getRequestDispatcher("/WEB-INF/vues/panier.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        List<String> panier = panier(session);
        String action = request.getParameter("action");
        String code = request.getParameter("code");
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");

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
