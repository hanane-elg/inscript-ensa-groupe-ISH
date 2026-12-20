package ma.ensaf.inscript.dao;

import java.util.List;

import ma.ensaf.inscript.model.Module;

/**
 * L'accès aux modules. prendrePlace a disparu : retirer une place fait partie d'une inscription,
 * donc du service, dans la même transaction.
 */
public interface ModuleDao {

    /** Tous les modules, triés par filière, semestre, code. */
    List<Module> findAll();

    /** Les modules d'une filière, triés par semestre, code. */
    List<Module> findByFiliere(String filiere);

    /** @return le module, ou null s'il n'existe pas */
    Module findByCode(String code);

    void save(Module module);

    void delete(String code);
}
