package ma.ensaf.inscript.dao;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import ma.ensaf.inscript.model.Module;

/**
 * ModuleDao en JPA. Créé UNE fois par le conteneur CDI (@ApplicationScoped) ; chaque méthode
 * s'exécute dans une transaction (@Transactional) ; l'EntityManager est injecté par le serveur.
 */
@ApplicationScoped
@Transactional
public class ModuleDaoJpa implements ModuleDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Module> findAll() {
        return em.createQuery("SELECT m FROM Module m ORDER BY m.filiere, m.semestre, m.code", Module.class)
                .getResultList();
    }

    @Override
    public List<Module> findByFiliere(String filiere) {
        return em.createQuery(
                "SELECT m FROM Module m WHERE m.filiere = :filiere ORDER BY m.semestre, m.code", Module.class)
                .setParameter("filiere", filiere)
                .getResultList();
    }

    @Override
    public Module findByCode(String code) {
        return code == null ? null : em.find(Module.class, code);
    }

    @Override
    public void save(Module module) {
        em.persist(module);
    }

    @Override
    public void delete(String code) {
        Module module = em.find(Module.class, code);
        if (module != null) {
            em.remove(module);
        }
    }
}
