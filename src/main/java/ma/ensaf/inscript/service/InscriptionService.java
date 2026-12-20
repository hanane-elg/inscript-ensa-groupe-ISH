package ma.ensaf.inscript.service;

import java.time.LocalDate;
import java.util.List;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensaf.inscript.model.Etudiant;
import ma.ensaf.inscript.model.Inscription;
import ma.ensaf.inscript.model.Module;

/**
 * Les règles métier. Chaque méthode publique est UNE transaction : le conteneur l'ouvre à l'entrée et
 * la valide à la sortie, ou l'annule si une InscriptionException (rollback = true) est levée.
 */
@Stateless
public class InscriptionService {

    @PersistenceContext
    private EntityManager em;

    public Etudiant authentifier(String cne, String motDePasse) {
        Etudiant e = etudiant(cne);
        return (e != null && e.getMotDePasse() != null && e.getMotDePasse().equals(motDePasse)) ? e : null;
    }

    public Etudiant etudiant(String cne) {
        if (cne == null) {
            return null;
        }
        List<Etudiant> r = em.createQuery("SELECT e FROM Etudiant e WHERE e.cne = :cne", Etudiant.class)
                .setParameter("cne", cne)
                .getResultList();
        return r.isEmpty() ? null : r.get(0);
    }

    /** Les modules auxquels l'étudiant est inscrit. */
    public List<Module> inscriptionsDe(String cne) {
        return em.createQuery("SELECT i.module FROM Inscription i WHERE i.etudiant.cne = :cne "
                + "ORDER BY i.module.code", Module.class)
                .setParameter("cne", cne)
                .getResultList();
    }

    /** Les étudiants inscrits à un module. */
    public List<Etudiant> inscritsA(String code) {
        return em.createQuery("SELECT i.etudiant FROM Inscription i WHERE i.module.code = :code "
                + "ORDER BY i.etudiant.cne", Etudiant.class)
                .setParameter("code", code)
                .getResultList();
    }

    /** Inscription à UN module : R2, puis R1 et R3 dans ajouter(). Une transaction. */
    public void inscrire(String cne, String code) {
        Etudiant etudiant = etudiant(cne);
        Module module = code == null ? null : em.find(Module.class, code);
        if (etudiant == null || module == null) {
            throw new InscriptionException("Étudiant ou module inconnu");
        }
        if (dejaInscrit(etudiant, module)) {                                    // R2
            throw new InscriptionException("Déjà inscrit(e) à " + code);
        }
        ajouter(etudiant, module);
    }

    /**
     * R4 : inscription à tout un semestre, entièrement ou pas du tout. Le premier refus lève une
     * InscriptionException : la transaction est annulée, aucune des inscriptions déjà persistées n'est gardée.
     * @return le nombre de NOUVELLES inscriptions
     */
    public int inscrireAuSemestre(String cne, int semestre) {
        Etudiant etudiant = etudiant(cne);
        if (etudiant == null) {
            throw new InscriptionException("Étudiant inconnu : " + cne);
        }
        List<Module> modules = em.createQuery("SELECT m FROM Module m WHERE m.filiere = :f AND m.semestre = :s "
                + "ORDER BY m.code", Module.class)
                .setParameter("f", etudiant.getFiliere())
                .setParameter("s", semestre)
                .getResultList();
        int nouvelles = 0;
        for (Module module : modules) {
            if (dejaInscrit(etudiant, module)) {
                continue;                                                       // déjà inscrit : on ignore
            }
            ajouter(etudiant, module);
            nouvelles++;
        }
        em.flush();                                                             // envoie les INSERT/UPDATE maintenant
        return nouvelles;
    }

    /** Les inscriptions (avec leur module et leur date) d'un étudiant : pour l'API REST. */
    public List<Inscription> inscriptions(String cne) {
        return em.createQuery("SELECT i FROM Inscription i JOIN FETCH i.module WHERE i.etudiant.cne = :cne "
                + "ORDER BY i.module.code", Inscription.class)
                .setParameter("cne", cne)
                .getResultList();
    }

    /**
     * R5 : seul un administrateur annule une inscription. Contrôlé ICI par le conteneur EJB (@RolesAllowed),
     * en plus des contraintes de web.xml : une autre porte d'entrée (Faces, servlet) ne contournerait pas la règle.
     * La place est rendue dans la même transaction.
     * @return false si l'inscription n'existe pas
     */
    @RolesAllowed("admin")
    public boolean desinscrire(String cne, String code) {
        List<Inscription> trouvees = em.createQuery("SELECT i FROM Inscription i "
                + "WHERE i.etudiant.cne = :cne AND i.module.code = :code", Inscription.class)
                .setParameter("cne", cne)
                .setParameter("code", code)
                .getResultList();
        if (trouvees.isEmpty()) {
            return false;
        }
        Inscription inscription = trouvees.get(0);
        Module module = inscription.getModule();
        em.remove(inscription);
        module.setPlaces(module.getPlaces() + 1);                              // R3 : une annulation rend une place
        return true;
    }

    // ------------------------------------------------------------------------------------------

    private boolean dejaInscrit(Etudiant etudiant, Module module) {
        Long n = em.createQuery("SELECT COUNT(i) FROM Inscription i WHERE i.etudiant = :e AND i.module = :m",
                Long.class)
                .setParameter("e", etudiant)
                .setParameter("m", module)
                .getSingleResult();
        return n > 0;
    }

    private void ajouter(Etudiant etudiant, Module module) {
        if (!module.getFiliere().equals(etudiant.getFiliere())) {               // R1
            throw new InscriptionException(module.getCode()
                    + " n'est pas un module de la filière " + etudiant.getFiliere());
        }
        if (module.isComplet()) {                                               // R3
            throw new InscriptionException(module.getCode() + " est complet");
        }
        em.persist(new Inscription(etudiant, module, LocalDate.now()));
        // Pour provoquer la course (TP 3, étape 6), décommentez TEMPORAIREMENT la ligne suivante :
        // try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        module.setPlaces(module.getPlaces() - 1);   // entité gérée : UPDATE ... WHERE version = ? à la validation
    }
}
