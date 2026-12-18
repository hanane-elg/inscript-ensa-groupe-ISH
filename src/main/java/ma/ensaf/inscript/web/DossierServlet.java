package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Module;

/** Le dossier de l'étudiant connecté (protégé par AuthFilter). Vue : dossier.jsp. */
@WebServlet("/etudiant/dossier")
public class DossierServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        Etudiant etudiant = donnees.etudiant((String) session.getAttribute("cne"));
        List<Module> inscriptions = donnees.inscriptionsDe(etudiant.getCne());
        List<?> panier = (List<?>) session.getAttribute("panier");

        Flash.transferer(request);
        request.setAttribute("titre", "Dossier de " + etudiant.getPrenom() + " " + etudiant.getNom());
        request.setAttribute("etudiant", etudiant);
        request.setAttribute("inscriptions", inscriptions);
        request.setAttribute("taillePanier", panier == null ? 0 : panier.size());
        request.setAttribute("connectes", getServletContext().getAttribute("connectes"));
        request.getRequestDispatcher("/WEB-INF/vues/dossier.jsp").forward(request, response);
    }
}
