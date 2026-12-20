package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;

/** Situation 1, extension : un mapping par extension. /inscript/catalogue.csv télécharge le catalogue. */
@WebServlet("*.csv")
public class CsvServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private ModuleDao moduleDao;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!request.getServletPath().equals("/catalogue.csv")) {       // pathInfo vaut null ici
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Fichier inconnu : " + request.getServletPath());
            return;
        }
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"catalogue.csv\"");
        PrintWriter out = response.getWriter();
        out.print("code;intitule;filiere;semestre;places\n");
        for (Module m : moduleDao.findAll()) {
            out.print(m.getCode() + ";" + m.getIntitule() + ";" + m.getFiliere() + ";"
                    + m.getSemestre() + ";" + m.getPlaces() + "\n");
        }
    }
}
