package ma.ensaf.inscript.web;

import java.io.IOException;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.service.InscriptionService;

/** Supprimer un module (POST, puis redirection). Refusé si le module a des inscrits. */
@WebServlet("/admin/modules/supprimer")
public class SupprimerModuleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private ModuleDao moduleDao;

    @Inject
    private InscriptionService service;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = request.getParameter("code");
        if (moduleDao.findByCode(code) == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
            return;
        }
        if (!service.inscritsA(code).isEmpty()) {
            request.getSession().setAttribute("flash", code + " a des inscrits : suppression refusée");
        } else {
            moduleDao.delete(code);
            request.getSession().setAttribute("flash", code + " supprimé");
        }
        response.sendRedirect(request.getContextPath() + "/admin/inscrits");
    }
}
