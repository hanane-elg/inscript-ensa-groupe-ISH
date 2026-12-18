package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Module;

/**
 * Page d'administration (protégée par AdminFilter). Vue : inscrits.jsp.
 *   /admin/inscrits              attribut "lignes" : une Map (module, inscrits) par module
 *   /admin/inscrits?code=M231    attributs "module" et "inscrits" : la liste des inscrits
 */
@WebServlet("/admin/inscrits")
public class InscritsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        String code = request.getParameter("code");

        if (code == null) {
            List<Map<String, Object>> lignes = new ArrayList<>();
            for (Module m : donnees.modules()) {
                lignes.add(Map.of("module", m, "inscrits", donnees.inscritsA(m.getCode()).size()));
            }
            Flash.transferer(request);
            request.setAttribute("titre", "Administration");
            request.setAttribute("lignes", lignes);
        } else {
            Module m = donnees.module(code);
            if (m == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
                return;
            }
            List<Etudiant> inscrits = donnees.inscritsA(code);
            request.setAttribute("titre", "Inscrits à " + m.getCode() + " (" + inscrits.size() + ")");
            request.setAttribute("module", m);
            request.setAttribute("inscrits", inscrits);
        }
        request.getRequestDispatcher("/WEB-INF/vues/inscrits.jsp").forward(request, response);
    }
}
