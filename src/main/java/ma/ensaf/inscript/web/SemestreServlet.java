package ma.ensaf.inscript.web;

import java.io.IOException;

import jakarta.ejb.EJBException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.service.InscriptionException;
import ma.ensaf.inscript.service.InscriptionService;

/** POST /etudiant/semestre : s'inscrire à tout un semestre (R4), puis redirection vers le dossier. */
@WebServlet("/etudiant/semestre")
public class SemestreServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private InscriptionService service;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String cne = (String) session.getAttribute("cne");
        int semestre;
        try {
            semestre = Integer.parseInt(request.getParameter("semestre").strip());
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Semestre invalide");
            return;
        }
        try {
            int n = service.inscrireAuSemestre(cne, semestre);
            session.setAttribute("flash", n + " inscription(s) au semestre " + semestre);
        } catch (InscriptionException e) {
            session.setAttribute("flash", e.getMessage());          // le message du premier refus
        } catch (EJBException e) {
            session.setAttribute("flash", App.conflitDeVersion(e)
                    ? "Un module vient d'être modifié par une autre inscription : réessayez"
                    : "Erreur technique : réessayez");
        }
        response.sendRedirect(request.getContextPath() + "/etudiant/dossier");
    }
}
