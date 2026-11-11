package ma.ensaf.inscript.filtre;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Situation 4 : en maintenance, l'application répond 503 sans appeler la servlet,
 * sauf pour l'administration et la connexion.
 */
public class MaintenanceFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String chemin = request.getServletPath();
        boolean maintenance = Boolean.TRUE.equals(request.getServletContext().getAttribute("maintenance"));
        if (maintenance && !chemin.startsWith("/admin") && !chemin.equals("/connexion")) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Inscript'ENSA est en maintenance, revenez dans quelques minutes");
            return;                                          // pas de chain.doFilter : la servlet n'est pas appelée
        }
        chain.doFilter(request, response);
    }
}
