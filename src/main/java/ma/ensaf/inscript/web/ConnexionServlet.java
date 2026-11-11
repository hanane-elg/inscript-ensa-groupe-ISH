package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collections;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Etudiant;

/**
 * Situation 3 : la connexion. Un étudiant se connecte avec son CNE, l'administrateur avec "admin".
 * Ce qu'on range dans la session : "cne" (étudiant) ou "role" = "admin".
 */
@WebServlet("/connexion")
public class ConnexionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        afficher(request, response, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String identifiant = request.getParameter("identifiant");
        String motDePasse = request.getParameter("motDePasse");
        Donnees donnees = Page.donnees(request);

        if (donnees.estAdmin(identifiant, motDePasse)) {
            HttpSession session = sessionPropre(request);
            session.setAttribute("role", "admin");
            response.sendRedirect(request.getContextPath() + "/admin/inscrits");
            return;
        }
        Etudiant etudiant = donnees.connecter(identifiant, motDePasse);
        if (etudiant == null) {
            afficher(request, response, "CNE ou mot de passe incorrect");
            return;
        }
        HttpSession session = sessionPropre(request);
        session.setAttribute("role", "etudiant");
        session.setAttribute("cne", etudiant.getCne());
        response.sendRedirect(request.getContextPath() + "/etudiant/dossier");
    }

    /**
     * La session de l'utilisateur qui vient de se connecter : nouvel identifiant (contre la fixation
     * de session) et plus rien de l'utilisateur précédent, si quelqu'un était déjà connecté dans ce
     * navigateur (sinon Hajar hériterait du panier de Salma).
     */
    private HttpSession sessionPropre(HttpServletRequest request) {
        HttpSession session = request.getSession();
        request.changeSessionId();
        for (String nom : Collections.list(session.getAttributeNames())) {
            session.removeAttribute(nom);
        }
        return session;
    }

    private void afficher(HttpServletRequest request, HttpServletResponse response, String erreur)
            throws ServletException, IOException {
        PrintWriter out = Page.debut(request, response, "Connexion");
        if (erreur != null) {
            out.println("<p style='color:red'>" + Html.echapper(erreur) + "</p>");
        }
        out.println("<form method='post' action='" + request.getContextPath() + "/connexion'>");
        out.println("<p>CNE (ou admin) : <input name='identifiant' required></p>");
        out.println("<p>Mot de passe : <input type='password' name='motDePasse' required></p>");
        out.println("<p><button>Se connecter</button></p></form>");
        Page.fin(request, response);
    }
}
