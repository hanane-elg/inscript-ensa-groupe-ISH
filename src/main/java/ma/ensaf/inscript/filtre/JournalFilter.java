package ma.ensaf.inscript.filtre;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Situation 4 : trace chaque requête AVANT la servlet, et son statut et sa durée APRÈS. */
public class JournalFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        long debut = System.currentTimeMillis();
        System.out.println("--> " + request.getMethod() + " " + request.getRequestURI());
        chain.doFilter(request, response);                   // la suite : autres filtres, puis la servlet
        System.out.println("<-- " + response.getStatus() + " " + request.getRequestURI()
                + " en " + (System.currentTimeMillis() - debut) + " ms");
    }
}
