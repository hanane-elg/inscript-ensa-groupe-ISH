package ma.ensaf.inscript.web;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Situation 2 : le pied commun, inclus à la fin de chaque page.
 * Il affiche aussi la décomposition de l'URL reçue (situation 1), pour observer forward et include.
 */
@WebServlet("/fragments/pied")
public class PiedServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getDispatcherType() != DispatcherType.INCLUDE) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        PrintWriter out = response.getWriter();
        out.println("<footer><hr><small>");
        out.println("ENSA Fès, année " + Html.echapper(getServletContext().getInitParameter("anneeUniversitaire"))
                + "<br>");
        out.println("Requête : " + request.getMethod() + " " + Html.echapper(request.getRequestURI())
                + " | servletPath = " + Html.echapper(request.getServletPath())
                + " | pathInfo = " + Html.echapper(String.valueOf(request.getPathInfo()))
                + " | queryString = " + Html.echapper(String.valueOf(request.getQueryString())) + "<br>");
        out.println("Fragment inclus : " + Html.echapper(String.valueOf(request.getAttribute("jakarta.servlet.include.request_uri")))
                + " | arrivé par forward depuis : "
                + Html.echapper(String.valueOf(request.getAttribute("jakarta.servlet.forward.request_uri"))));
        out.println("</small></footer></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
