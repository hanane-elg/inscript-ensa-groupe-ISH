package ma.ensaf.inscript.web;

import java.util.concurrent.atomic.AtomicInteger;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;

/**
 * Situation 3 : compte les étudiants connectés. Un étudiant est connecté quand sa session
 * contient l'attribut "cne" ; il ne l'est plus quand l'attribut disparaît
 * (déconnexion, expiration de la session).
 */
@WebListener
public class PresenceListener implements ServletContextListener, HttpSessionAttributeListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        sce.getServletContext().setAttribute("connectes", new AtomicInteger());
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        if (event.getName().equals("cne")) {
            compteur(event).incrementAndGet();
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
        if (event.getName().equals("cne")) {
            compteur(event).decrementAndGet();
        }
    }

    private static AtomicInteger compteur(HttpSessionBindingEvent event) {
        return (AtomicInteger) event.getSession().getServletContext().getAttribute("connectes");
    }
}
