package ma.ensaf.inscript.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Donnees;

/**
 * Supprimer un module (administrateur, protégé par AdminFilter), en POST seulement.
 * Un module qui a des inscrits ne se supprime pas. Se termine par une redirection (PRG).
 */
@WebServlet("/admin/modules/supprimer")
public class SupprimerModuleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        ModuleDao moduleDao = (ModuleDao) getServletContext().getAttribute("moduleDao");
        String code = request.getParameter("code");

        if (code == null || moduleDao.findByCode(code) == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
            return;
        }
        if (!donnees.inscritsA(code).isEmpty()) {
            request.getSession().setAttribute("flash", code + " a des inscrits : suppression refusée");
        } else {
            moduleDao.delete(code);
            request.getSession().setAttribute("flash", code + " supprimé");
        }
        response.sendRedirect(request.getContextPath() + "/admin/inscrits");
    }
}
