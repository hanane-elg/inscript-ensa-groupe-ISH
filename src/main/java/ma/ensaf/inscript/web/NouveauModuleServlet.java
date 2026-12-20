package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;

/** Créer un module (administrateur) : cinq contrôles, un message par champ, valeurs conservées. */
@WebServlet("/admin/modules/nouveau")
public class NouveauModuleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private ModuleDao dao;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("erreurs", Map.of());
        App.vue(request, response, "Nouveau module", "formulaire-module.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = request.getParameter("code");
        String intitule = request.getParameter("intitule");
        String filiere = request.getParameter("filiere");
        Map<String, String> erreurs = new LinkedHashMap<>();

        if (code == null || !code.matches("[A-Z][0-9]{3}")) {
            erreurs.put("code", "Une lettre majuscule et trois chiffres (ex. M231)");
        } else if (dao.findByCode(code) != null) {               // unicité : findByCode
            erreurs.put("code", "Ce code existe déjà");
        }
        if (intitule == null || intitule.isBlank()) {
            erreurs.put("intitule", "L'intitulé est obligatoire");
        }
        if (!App.filiereExiste(filiere)) {
            erreurs.put("filiere", "Filière inconnue");
        }
        Integer semestre = entier(request.getParameter("semestre"));
        if (semestre == null || semestre < 1 || semestre > 10) {
            erreurs.put("semestre", "Un nombre de 1 à 10");
        }
        Integer places = entier(request.getParameter("places"));
        if (places == null || places < 0) {
            erreurs.put("places", "Un nombre positif ou nul");
        }
        if (!erreurs.isEmpty()) {
            request.setAttribute("erreurs", erreurs);
            App.vue(request, response, "Nouveau module", "formulaire-module.jsp");  // les paramètres sont encore là
            return;
        }
        dao.save(new Module(code, intitule.strip(), filiere, semestre, places));
        response.sendRedirect(request.getContextPath() + "/modules/" + code);
    }

    private static Integer entier(String texte) {
        try {
            return Integer.valueOf(texte.strip());
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }
}
