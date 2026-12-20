package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;

/**
 * Contrôleur du catalogue : une servlet, deux formes d'URL.
 *   /modules          la liste (paramètre facultatif ?filiere=GI)    -> modules.jsp
 *   /modules/M231     le détail d'un module (code dans getPathInfo()) -> module.jsp
 * La filière choisie est retenue dans un cookie (derniereFiliere).
 */
@WebServlet({"/modules", "/modules/*"})
public class ModulesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private ModuleDao moduleDao;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            lister(request, response);
        } else {
            detailler(pathInfo.substring(1), request, response);
        }
    }

    private void lister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String filiere = request.getParameter("filiere");
        if (filiere == null) {
            filiere = lireCookie(request, "derniereFiliere");
            if (filiere != null && !App.filiereExiste(filiere)) {
                filiere = null;                                   // un cookie périmé ou trafiqué est ignoré
            }
        } else if (filiere.equals("toutes")) {
            filiere = null;
            ecrireCookie(response, "derniereFiliere", "", 0);     // 0 : supprimer le cookie
        } else if (App.filiereExiste(filiere)) {
            ecrireCookie(response, "derniereFiliere", filiere, 30 * 24 * 3600);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Filière inconnue : " + filiere);
            return;
        }
        List<Module> modules = filiere == null ? moduleDao.findAll() : moduleDao.findByFiliere(filiere);

        request.setAttribute("modules", modules);
        request.setAttribute("filiere", filiere);
        // "message" peut déjà avoir été déposé par RechercheServlet (forward)
        App.vue(request, response,
                filiere == null ? "Catalogue des modules" : "Catalogue des modules " + filiere, "modules.jsp");
    }

    private void detailler(String code, HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Module m = moduleDao.findByCode(code);
        if (m == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Module inconnu : " + code);
            return;
        }
        HttpSession session = request.getSession(false);
        boolean peutAjouter = session != null && session.getAttribute("cne") != null && !m.isComplet();
        request.setAttribute("module", m);
        request.setAttribute("peutAjouter", peutAjouter);
        App.vue(request, response, m.getCode() + " - " + m.getIntitule(), "module.jsp");
    }

    private static String lireCookie(HttpServletRequest request, String nom) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals(nom)) {
                    return c.getValue();
                }
            }
        }
        return null;
    }

    private static void ecrireCookie(HttpServletResponse response, String nom, String valeur, int secondes) {
        Cookie cookie = new Cookie(nom, valeur);
        cookie.setMaxAge(secondes);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }
}
