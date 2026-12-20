package ma.ensaf.inscript.model;

/** Une ligne du tableau de bord d'administration : un module et son nombre d'inscrits. */
public class LigneInscrits {

    private final Module module;
    private final int inscrits;

    public LigneInscrits(Module module, int inscrits) {
        this.module = module;
        this.inscrits = inscrits;
    }

    public Module getModule() {
        return module;
    }

    public int getInscrits() {
        return inscrits;
    }
}
