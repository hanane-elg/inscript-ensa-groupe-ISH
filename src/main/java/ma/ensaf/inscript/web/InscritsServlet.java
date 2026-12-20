package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.LigneInscrits;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.service.InscriptionService;

/** Administration : tableau de bord, ou (avec ?code=M231) les inscrits d'un module. */
@WebServlet("/admin/inscrits")
public class InscritsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private ModuleDao moduleDao;

    @Inject
    private InscriptionService service;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = request.getParameter("code");
        if (code == null) {
            List<LigneInscrits> lignes = new ArrayList<>();
            for (Module m : moduleDao.findAll()) {
                lignes.add(new LigneInscrits(m, service.inscritsA(m.getCode()).size()));
            }
            request.setAttribute("lignes", lignes);
            request.setAttribute("maintenance",
                    Boolean.TRUE.equals(getServletContext().getAttribute("maintenance")));
            App.flash(request);
            App.vue(request, response, "Administration", "inscrits.jsp");
            return;
        }
        Module m = moduleDao.findByCode(code);
        if (m == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
            return;
        }
        List<Etudiant> inscrits = service.inscritsA(code);
        request.setAttribute("module", m);
        request.setAttribute("inscrits", inscrits);
        App.vue(request, response, "Inscrits à " + m.getCode() + " (" + inscrits.size() + ")", "inscrits.jsp");
    }
}
