package ma.ensaf.inscript.web;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.EJBException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.service.InscriptionException;
import ma.ensaf.inscript.service.InscriptionService;

/** Le panier (en session, seule donnée « en mémoire »). La validation passe par le service. */
@WebServlet(urlPatterns = "/etudiant/panier", loadOnStartup = 1)
public class PanierServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private ModuleDao moduleDao;

    @Inject
    private InscriptionService service;

    @Override
    public void init() throws ServletException {
        System.out.println(">>> PanierServlet.init()");
    }

    @Override
    public void destroy() {
        System.out.println(">>> PanierServlet.destroy()");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Module> modules = new ArrayList<>();
        for (String code : panier(request.getSession())) {
            Module m = moduleDao.findByCode(code);
            if (m != null) {
                modules.add(m);
            }
        }
        request.setAttribute("modules", modules);
        App.flash(request);
        App.vue(request, response, "Mon panier", "panier.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        List<String> panier = panier(session);
        String action = request.getParameter("action");
        String code = request.getParameter("code");

        if ("ajouter".equals(action)) {
            if (moduleDao.findByCode(code) == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Module inconnu : " + code);
                return;
            }
            if (!panier.contains(code)) {
                panier.add(code);
            }
            session.setAttribute("flash", code + " ajouté au panier");
        } else if ("retirer".equals(action)) {
            panier.remove(code);
            session.setAttribute("flash", code + " retiré du panier");
        } else if ("valider".equals(action)) {
            valider(session, panier);
            response.sendRedirect(request.getContextPath() + "/etudiant/dossier");
            return;
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue : " + action);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/etudiant/panier");
    }

    /** Un appel au service = une transaction. Un refus n'arrête pas les autres. */
    private void valider(HttpSession session, List<String> panier) {
        String cne = (String) session.getAttribute("cne");
        List<String> refus = new ArrayList<>();
        int acceptees = 0;
        for (String code : new ArrayList<>(panier)) {
            try {
                service.inscrire(cne, code);
                acceptees++;
            } catch (InscriptionException e) {
                refus.add(e.getMessage());
            } catch (EJBException e) {
                // le perdant d'une course sur la dernière place (@Version) : message clair, pas de 500
                refus.add(App.conflitDeVersion(e)
                        ? code + " vient d'être modifié par une autre inscription : réessayez"
                        : code + " : erreur technique, réessayez");
            }
        }
        panier.clear();
        session.setAttribute("flash", acceptees + " inscription(s) validée(s)"
                + (refus.isEmpty() ? "" : ". Refusées : " + String.join(" ; ", refus)));
    }

    @SuppressWarnings("unchecked")
    private static List<String> panier(HttpSession session) {
        List<String> panier = (List<String>) session.getAttribute("panier");
        if (panier == null) {
            panier = new ArrayList<>();
            session.setAttribute("panier", panier);
        }
        return panier;
    }
}
