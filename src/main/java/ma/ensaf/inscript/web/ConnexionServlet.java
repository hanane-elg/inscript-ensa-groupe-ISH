package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.Collections;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.service.InscriptionService;

/**
 * Connexion. Étudiants : vérifiés par le service (base de données). Administrateur : vérifié ici,
 * avec le mot de passe du context-param admin.motDePasse (au TP 4, c'est le serveur qui s'en chargera).
 */
@WebServlet("/connexion")
public class ConnexionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private InscriptionService service;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        App.vue(request, response, "Connexion", "connexion.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String identifiant = request.getParameter("identifiant");
        String motDePasse = request.getParameter("motDePasse");

        String mdpAdmin = getServletContext().getInitParameter("admin.motDePasse");
        if ("admin".equals(identifiant) && mdpAdmin != null && mdpAdmin.equals(motDePasse)) {
            sessionPropre(request).setAttribute("role", "admin");
            response.sendRedirect(request.getContextPath() + "/admin/inscrits");
            return;
        }
        Etudiant etudiant = service.authentifier(identifiant, motDePasse);
        if (etudiant == null) {
            request.setAttribute("erreur", "CNE ou mot de passe incorrect");
            App.vue(request, response, "Connexion", "connexion.jsp");
            return;
        }
        HttpSession session = sessionPropre(request);
        session.setAttribute("role", "etudiant");
        session.setAttribute("cne", etudiant.getCne());
        response.sendRedirect(request.getContextPath() + "/etudiant/dossier");
    }

    private HttpSession sessionPropre(HttpServletRequest request) {
        HttpSession session = request.getSession();
        request.changeSessionId();
        for (String nom : Collections.list(session.getAttributeNames())) {
            session.removeAttribute(nom);
        }
        return session;
    }
}
