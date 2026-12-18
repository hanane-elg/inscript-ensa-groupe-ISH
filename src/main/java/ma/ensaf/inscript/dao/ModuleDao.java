package ma.ensaf.inscript.dao;

import java.util.List;

import ma.ensaf.inscript.model.Module;

/** L'accès aux modules. Les servlets ne connaissent que cette interface, jamais SQL. */
public interface ModuleDao {

    /** Tous les modules, triés par filière, semestre, code. */
    List<Module> findAll();

    /** Les modules d'une filière, triés par semestre, code. */
    List<Module> findByFiliere(String filiere);

    /** @return le module, ou null s'il n'existe pas */
    Module findByCode(String code);

    /** INSERT. */
    void save(Module module);

    /** DELETE. */
    void delete(String code);

    /** Retire une place s'il en reste. @return true si la place est prise, false si le module est complet. */
    boolean prendrePlace(String code);
}
