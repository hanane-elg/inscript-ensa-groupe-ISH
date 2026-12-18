package ma.ensaf.inscript.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import ma.ensaf.inscript.dao.ModuleDao;

/**
 * Les données d'Inscript'ENSA, version 2.
 * Les MODULES sont dans MySQL, derrière le ModuleDao. Les étudiants et les inscriptions restent
 * en mémoire (ils passeront en base au TP 3).
 */
public class Donnees {

    private final ModuleDao moduleDao;
    private final Map<String, Etudiant> etudiants = new ConcurrentHashMap<>();
    private final Map<String, List<String>> inscriptions = new ConcurrentHashMap<>();   // CNE -> codes

    /** Temps simulé d'une vérification en base, en millisecondes (situation 5 du TP 1). */
    private volatile long delaiVerificationMs;

    public Donnees(ModuleDao moduleDao) {
        this.moduleDao = moduleDao;
        ajouterEtudiant(new Etudiant("D130000101", "Alaoui", "Salma", "GI", "salma2026"));
        ajouterEtudiant(new Etudiant("D130000102", "Bennani", "Ahmed", "GM", "ahmed2026"));
        ajouterEtudiant(new Etudiant("D130000103", "El Idrissi", "Youssef", "GI", "youssef2026"));
        ajouterEtudiant(new Etudiant("D130000104", "Tazi", "Hajar", "GI", "hajar2026"));
    }

    // ------------------------------------------------------------------ modules (dans MySQL)

    /** Tous les modules, triés par filière, semestre puis code (le tri est fait par la base). */
    public List<Module> modules() {
        return moduleDao.findAll();
    }

    public List<Module> modulesDe(String filiere) {
        return moduleDao.findByFiliere(filiere);
    }

    /** @return le module, ou null s'il n'existe pas */
    public Module module(String code) {
        return code == null ? null : moduleDao.findByCode(code);
    }

    public void ajouterModule(Module module) {
        moduleDao.save(module);
    }

    public boolean filiereExiste(String filiere) {
        return "GI".equals(filiere) || "GM".equals(filiere);
    }

    // ------------------------------------------------------------------ étudiants et comptes (en mémoire)

    public Etudiant etudiant(String cne) {
        return cne == null ? null : etudiants.get(cne);
    }

    public void ajouterEtudiant(Etudiant etudiant) {
        etudiants.put(etudiant.getCne(), etudiant);
    }

    /** @return l'étudiant si le CNE et le mot de passe sont bons, sinon null */
    public Etudiant connecter(String cne, String motDePasse) {
        Etudiant e = etudiant(cne);
        return (e != null && e.getMotDePasse().equals(motDePasse)) ? e : null;
    }

    /** Un seul compte administrateur. */
    public boolean estAdmin(String identifiant, String motDePasse) {
        return "admin".equals(identifiant) && "admin2026".equals(motDePasse);
    }

    // ------------------------------------------------------------------ inscriptions (en mémoire)

    /** Les modules auxquels l'étudiant est inscrit. */
    public List<Module> inscriptionsDe(String cne) {
        return inscriptions.getOrDefault(cne, List.of()).stream()
                .map(this::module)
                .filter(m -> m != null)
                .toList();
    }

    /** Les étudiants inscrits à un module. */
    public List<Etudiant> inscritsA(String code) {
        List<Etudiant> liste = new ArrayList<>();
        inscriptions.forEach((cne, codes) -> {
            if (codes.contains(code)) {
                liste.add(etudiant(cne));
            }
        });
        liste.sort(Comparator.comparing(Etudiant::getNom));
        return liste;
    }

    public int nombreInscriptions() {
        return inscriptions.values().stream().mapToInt(List::size).sum();
    }

    /**
     * Inscrit un étudiant à un module, en appliquant les règles R1, R2 et R3.
     * Plus de synchronized : la dernière place est protégée par la base (prendrePlace).
     * @throws InscriptionRefusee si une règle n'est pas respectée
     */
    public void inscrire(String cne, String code) {
        Etudiant etudiant = etudiant(cne);
        Module module = module(code);
        if (etudiant == null || module == null) {
            throw new InscriptionRefusee("Étudiant ou module inconnu");
        }
        if (!module.getFiliere().equals(etudiant.getFiliere())) {                       // R1
            throw new InscriptionRefusee(code + " n'est pas un module de la filière " + etudiant.getFiliere());
        }
        List<String> codes = inscriptions.computeIfAbsent(cne, k -> new CopyOnWriteArrayList<>());
        if (codes.contains(code)) {                                                     // R2
            throw new InscriptionRefusee("Déjà inscrit(e) à " + code);
        }
        attendre(delaiVerificationMs);            // simule le temps d'une vérification en base
        if (!moduleDao.prendrePlace(code)) {                                            // R3, vérifié par la base
            throw new InscriptionRefusee(code + " est complet");
        }
        codes.add(code);
    }

    public long getDelaiVerificationMs() {
        return delaiVerificationMs;
    }

    public void setDelaiVerificationMs(long delaiVerificationMs) {
        this.delaiVerificationMs = delaiVerificationMs;
    }

    private static void attendre(long ms) {
        if (ms > 0) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
