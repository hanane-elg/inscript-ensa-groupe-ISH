package ma.ensaf.inscript.jsf;

import java.io.Serializable;
import java.util.List;
import java.util.TreeSet;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJBException;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import ma.ensaf.inscript.dao.ModuleDao;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Module;
import ma.ensaf.inscript.service.InscriptionException;
import ma.ensaf.inscript.service.InscriptionService;

/**
 * Le bean de la page /etudiant/catalogue.xhtml. @ViewScoped : il vit tant que l'utilisateur reste sur la page
 * (les requêtes AJAX successives le retrouvent : le semestre choisi n'est pas perdu). Serializable : exigé par Weld.
 */
@Named("catalogue")
@ViewScoped
public class Catalogue implements Serializable {

    private static final long serialVersionUID = 1L;

    // transient : le SecurityContext n'est pas sérialisable ; on n'en a besoin qu'à l'initialisation
    @Inject
    private transient SecurityContext securite;

    @Inject
    private InscriptionService service;

    @Inject
    private ModuleDao moduleDao;

    private String cne;
    private String filiere;
    private List<Integer> semestres;
    private Integer semestre;

    // les entités ne sont pas sérialisables : rechargées à la demande
    private transient List<Module> modules;

    @PostConstruct
    void init() {
        cne = securite.getCallerPrincipal().getName();                  // l'identifiant d'un étudiant est son CNE
        Etudiant etudiant = service.etudiant(cne);
        if (etudiant == null) {
            throw new IllegalStateException("Cette page est réservée aux étudiants : " + cne);
        }
        filiere = etudiant.getFiliere();
        TreeSet<Integer> tous = new TreeSet<>();
        for (Module m : moduleDao.findByFiliere(filiere)) {
            tous.add(m.getSemestre());
        }
        semestres = List.copyOf(tous);
        semestre = semestres.isEmpty() ? null : semestres.get(0);
    }

    public List<Module> getModules() {
        if (modules == null) {
            modules = moduleDao.findByFiliere(filiere).stream()
                    .filter(m -> semestre != null && m.getSemestre() == semestre)
                    .toList();
        }
        return modules;
    }

    /** Appelée par le bouton « S'inscrire » de chaque ligne. */
    public void inscrire(String code) {
        FacesContext faces = FacesContext.getCurrentInstance();
        try {
            service.inscrire(cne, code);
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Inscription enregistrée : " + code, null));
        } catch (InscriptionException e) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Inscription refusée : " + e.getMessage(), null));
        } catch (EJBException e) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Inscription refusée : " + code + " vient d'être modifié, réessayez", null));
        }
        modules = null;                                                 // les places ont changé : recharger
    }

    public String getFiliere() { return filiere; }

    public List<Integer> getSemestres() { return semestres; }

    public Integer getSemestre() { return semestre; }

    public void setSemestre(Integer semestre) {
        this.semestre = semestre;
        this.modules = null;
    }
}
