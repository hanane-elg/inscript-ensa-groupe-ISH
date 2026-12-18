package ma.ensaf.inscript.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.model.Donnees;

/** Extension du TP 1 : /inscript/catalogue.csv télécharge le catalogue (le contenu est écrit par une vue JSP). */
@WebServlet("*.csv")
public class CsvServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!request.getServletPath().equals("/catalogue.csv")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Fichier inconnu : " + request.getServletPath());
            return;
        }
        Donnees donnees = (Donnees) getServletContext().getAttribute("donnees");
        response.setHeader("Content-Disposition", "attachment; filename=\"catalogue.csv\"");
        request.setAttribute("modules", donnees.modules());
        request.getRequestDispatcher("/WEB-INF/vues/catalogue-csv.jsp").forward(request, response);
    }
}
