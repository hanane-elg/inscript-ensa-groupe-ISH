package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.TreeSet;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.service.InscriptionService;

/** Le dossier de l'étudiant : inscriptions lues par le service + un bouton par semestre de sa filière. */
@WebServlet("/etudiant/dossier")
public class DossierServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private InscriptionService service;

    @Inject
    private ModuleDao moduleDao;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Etudiant etudiant = service.etudiant((String) session.getAttribute("cne"));
        if (etudiant == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Étudiant inconnu");
            return;
        }
        TreeSet<Integer> semestres = new TreeSet<>();
        for (Module m : moduleDao.findByFiliere(etudiant.getFiliere())) {
            semestres.add(m.getSemestre());
        }
        java.util.List<?> panier = (java.util.List<?>) session.getAttribute("panier");

        request.setAttribute("etudiant", etudiant);
        request.setAttribute("inscriptions", service.inscriptionsDe(etudiant.getCne()));
        request.setAttribute("semestres", semestres);
        request.setAttribute("taillePanier", panier == null ? 0 : panier.size());
        App.flash(request);
        App.vue(request, response, "Dossier de " + etudiant.getPrenom() + " " + etudiant.getNom(), "dossier.jsp");
    }
}
