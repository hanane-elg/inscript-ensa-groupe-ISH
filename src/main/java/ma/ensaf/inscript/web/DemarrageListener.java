package ma.ensaf.inscript.web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.ensaf.inscript.model.Donnees;

/**
 * Au démarrage de l'application : crée les données et les range dans le ServletContext,
 * où toutes les servlets les retrouvent avec getServletContext().getAttribute("donnees").
 */
@WebListener
public class DemarrageListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext application = sce.getServletContext();
        Donnees donnees = new Donnees();

        // Situation 5 : la configuration vient du web.xml, pas du code
        String delai = application.getInitParameter("delaiVerificationMs");
        if (delai != null) {
            donnees.setDelaiVerificationMs(Long.parseLong(delai.strip()));
        }

        application.setAttribute("donnees", donnees);
        System.out.println(">>> DemarrageListener.contextInitialized : " + donnees.modules().size()
                + " modules, delai de verification " + donnees.getDelaiVerificationMs() + " ms");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        Donnees donnees = (Donnees) sce.getServletContext().getAttribute("donnees");
        System.out.println(">>> DemarrageListener.contextDestroyed : "
                + donnees.nombreInscriptions() + " inscription(s) pendant cette execution");
    }
}
