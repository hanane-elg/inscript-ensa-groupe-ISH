package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;

/**
 * Situation 2 : chaque page = l'en-tête commun + son contenu + le pied commun.
 * L'en-tête et le pied sont produits par deux servlets, appelées par include.
 */
public final class Page {

    private Page() {
    }

    /** Écrit l'en-tête commun (titre, menu) et renvoie le flux pour écrire le contenu. */
    public static PrintWriter debut(HttpServletRequest request, HttpServletResponse response, String titre)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");   // ICI : une servlet incluse ne peut pas le faire
        request.setAttribute("titre", titre);                 // l'en-tête le lira
        request.getRequestDispatcher("/fragments/entete").include(request, response);
        return response.getWriter();
    }

    /** Écrit le pied commun et ferme la page. */
    public static void fin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/fragments/pied").include(request, response);
    }

    /** Les données de l'application, créées par DemarrageListener. */
    public static Donnees donnees(HttpServletRequest request) {
        return (Donnees) request.getServletContext().getAttribute("donnees");
    }
}
