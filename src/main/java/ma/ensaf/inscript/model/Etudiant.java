package ma.ensaf.inscript.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/** Un étudiant. Mot de passe en clair : acceptable jusqu'au TP 3 seulement (TP 4 : géré par le serveur). */
@Entity
@Table(name = "etudiant")
public class Etudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String cne;

    private String nom;
    private String prenom;
    private String filiere;

    @Column(name = "mot_de_passe")
    private String motDePasse;

    @OneToMany(mappedBy = "etudiant")
    private List<Inscription> inscriptions = new ArrayList<>();

    public Etudiant() {
    }

    public Etudiant(String cne, String nom, String prenom, String filiere, String motDePasse) {
        this.cne = cne;
        this.nom = nom;
        this.prenom = prenom;
        this.filiere = filiere;
        this.motDePasse = motDePasse;
    }

    public Long getId() { return id; }

    public String getCne() { return cne; }
    public void setCne(String cne) { this.cne = cne; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public List<Inscription> getInscriptions() { return inscriptions; }
}
