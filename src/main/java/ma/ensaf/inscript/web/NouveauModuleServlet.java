package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;
import ma.ensaf.inscript.model.Module;

/** Situation 4 : créer un module (administrateur). Les erreurs sont affichées champ par champ. */
@WebServlet("/admin/modules/nouveau")
public class NouveauModuleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        afficher(request, response, Map.of());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Donnees donnees = Page.donnees(request);
        String code = request.getParameter("code");
        String intitule = request.getParameter("intitule");
        String filiere = request.getParameter("filiere");
        Map<String, String> erreurs = new LinkedHashMap<>();

        if (code == null || !code.matches("[A-Z][0-9]{3}")) {
            erreurs.put("code", "Une lettre majuscule et trois chiffres (ex. M231)");
        } else if (donnees.module(code) != null) {
            erreurs.put("code", "Ce code existe déjà");
        }
        if (intitule == null || intitule.isBlank()) {
            erreurs.put("intitule", "L'intitulé est obligatoire");
        }
        if (!donnees.filiereExiste(filiere)) {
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
            afficher(request, response, erreurs);          // même requête : les valeurs saisies sont encore là
            return;
        }
        donnees.ajouterModule(new Module(code, intitule.strip(), filiere, semestre, places));
        response.sendRedirect(request.getContextPath() + "/modules/" + code);
    }

    private void afficher(HttpServletRequest request, HttpServletResponse response, Map<String, String> erreurs)
            throws ServletException, IOException {
        PrintWriter out = Page.debut(request, response, "Nouveau module");
        if (!erreurs.isEmpty()) {
            out.println("<p style='color:red'>Le formulaire contient " + erreurs.size() + " erreur(s).</p>");
        }
        out.println("<form method='post' action='" + request.getContextPath() + "/admin/modules/nouveau'>");
        champ(out, request, erreurs, "code", "Code");
        champ(out, request, erreurs, "intitule", "Intitulé");
        champ(out, request, erreurs, "filiere", "Filière (GI ou GM)");
        champ(out, request, erreurs, "semestre", "Semestre");
        champ(out, request, erreurs, "places", "Places");
        out.println("<p><button>Créer</button></p></form>");
        Page.fin(request, response);
    }

    private static void champ(PrintWriter out, HttpServletRequest request, Map<String, String> erreurs,
            String nom, String libelle) {
        String valeur = request.getParameter(nom);                     // null au premier affichage
        out.println("<p>" + libelle + " : <input name='" + nom + "' value='" + Html.echapper(valeur) + "'>");
        if (erreurs.containsKey(nom)) {
            out.println(" <span style='color:red'>" + Html.echapper(erreurs.get(nom)) + "</span>");
        }
        out.println("</p>");
    }

    private static Integer entier(String texte) {
        try {
            return Integer.valueOf(texte.strip());
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }
}
