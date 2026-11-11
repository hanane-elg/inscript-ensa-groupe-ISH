package ma.ensaf.inscript.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Situation 4 : active ou désactive le mode maintenance (un attribut du ServletContext). */
@WebServlet("/admin/maintenance")
public class MaintenanceServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean active = Boolean.TRUE.equals(getServletContext().getAttribute("maintenance"));
        getServletContext().setAttribute("maintenance", !active);
        response.sendRedirect(request.getContextPath() + "/admin/inscrits");
    }
}
