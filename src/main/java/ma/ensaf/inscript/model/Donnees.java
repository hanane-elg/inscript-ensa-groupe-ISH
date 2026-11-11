package ma.ensaf.inscript.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Les données d'Inscript'ENSA, en mémoire (pas encore de base de données : ce sera le TP 2).
 * Un seul objet pour toute l'application, créé au démarrage par DemarrageListener
 * et rangé dans le ServletContext sous le nom "donnees".
 * Les collections sont sûres en lecture et en écriture simultanées. La méthode inscrire()
 * ne l'était pas (situation 5) : ce corrigé la protège par un verrou sur le module.
 */
public class Donnees {

    private final Map<String, Module> modules = new ConcurrentHashMap<>();
    private final Map<String, Etudiant> etudiants = new ConcurrentHashMap<>();
    private final Map<String, List<String>> inscriptions = new ConcurrentHashMap<>();   // CNE -> codes

    /** Temps simulé d'une vérification en base, en millisecondes (situation 5). */
    private long delaiVerificationMs;

    public Donnees() {
        ajouterModule(new Module("M231", "Technologie Jakarta EE et frameworks avancés", "GI", 3, 40));
        ajouterModule(new Module("M232", "Bases de données avancées et NoSQL", "GI", 3, 35));
        ajouterModule(new Module("M233", "Réseaux et sécurité", "GI", 3, 0));
        ajouterModule(new Module("M241", "Intelligence artificielle", "GI", 4, 30));
        ajouterModule(new Module("M311", "Mécanique des fluides", "GM", 3, 25));
        ajouterModule(new Module("M312", "Conception assistée par ordinateur", "GM", 3, 20));
        ajouterEtudiant(new Etudiant("D130000101", "Alaoui", "Salma", "GI", "salma2026"));
        ajouterEtudiant(new Etudiant("D130000102", "Bennani", "Ahmed", "GM", "ahmed2026"));
        ajouterEtudiant(new Etudiant("D130000103", "El Idrissi", "Youssef", "GI", "youssef2026"));
        ajouterEtudiant(new Etudiant("D130000104", "Tazi", "Hajar", "GI", "hajar2026"));
    }

    // ------------------------------------------------------------------ modules

    /** Tous les modules, triés par filière, semestre puis code. */
    public List<Module> modules() {
        List<Module> liste = new ArrayList<>(modules.values());
        liste.sort(Comparator.comparing(Module::getFiliere)
                .thenComparingInt(Module::getSemestre)
                .thenComparing(Module::getCode));
        return liste;
    }

    /** Les modules d'une filière, ou une liste vide si la filière n'existe pas. */
    public List<Module> modulesDe(String filiere) {
        return modules().stream().filter(m -> m.getFiliere().equals(filiere)).toList();
    }

    /** @return le module, ou null s'il n'existe pas */
    public Module module(String code) {
        return code == null ? null : modules.get(code);
    }

    public void ajouterModule(Module module) {
        modules.put(module.getCode(), module);
    }

    public boolean filiereExiste(String filiere) {
        return "GI".equals(filiere) || "GM".equals(filiere);
    }

    // ------------------------------------------------------------------ étudiants et comptes

    /** @return l'étudiant, ou null si le CNE est inconnu */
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

    /** Un seul compte administrateur pour le TP 1. */
    public boolean estAdmin(String identifiant, String motDePasse) {
        return "admin".equals(identifiant) && "admin2026".equals(motDePasse);
    }

    // ------------------------------------------------------------------ inscriptions

    /** Les modules auxquels l'étudiant est inscrit. */
    public List<Module> inscriptionsDe(String cne) {
        return inscriptions.getOrDefault(cne, List.of()).stream().map(this::module).toList();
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
        // Situation 5 (correction) : vérifier puis écrire, sans qu'un autre thread passe entre les deux.
        // Un verrou PAR MODULE : deux inscriptions à deux modules différents ne s'attendent pas.
        synchronized (module) {
            if (module.isComplet()) {                                                   // R3
                throw new InscriptionRefusee(code + " est complet");
            }
            attendre(delaiVerificationMs);        // simule le temps d'une vérification en base
            module.setPlaces(module.getPlaces() - 1);
            codes.add(code);
        }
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
