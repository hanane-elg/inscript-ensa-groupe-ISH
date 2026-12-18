package ma.ensaf.inscript.web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.dao.ModuleDaoJdbc;
import ma.ensaf.inscript.model.Donnees;

/**
 * Au démarrage : lit la connexion à la base dans web.xml, crée UN SEUL ModuleDaoJdbc et les Donnees,
 * et les range dans le ServletContext (noms "moduleDao" et "donnees").
 */
@WebListener
public class DemarrageListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext application = sce.getServletContext();

        // Indispensable sous Tomcat quand le pilote est dans WEB-INF/lib
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Pilote MySQL introuvable : copiez le .jar dans WEB-INF/lib", e);
        }
        ModuleDao moduleDao = new ModuleDaoJdbc(
                application.getInitParameter("db.url"),
                application.getInitParameter("db.utilisateur"),
                application.getInitParameter("db.motDePasse"));
        application.setAttribute("moduleDao", moduleDao);

        Donnees donnees = new Donnees(moduleDao);
        String delai = application.getInitParameter("delaiVerificationMs");
        if (delai != null) {
            donnees.setDelaiVerificationMs(Long.parseLong(delai.strip()));
        }
        application.setAttribute("donnees", donnees);
        System.out.println(">>> DemarrageListener.contextInitialized : " + donnees.modules().size()
                + " modules (MySQL), delai de verification " + donnees.getDelaiVerificationMs() + " ms");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        Donnees donnees = (Donnees) sce.getServletContext().getAttribute("donnees");
        System.out.println(">>> DemarrageListener.contextDestroyed : "
                + donnees.nombreInscriptions() + " inscription(s) pendant cette execution");
    }
}
