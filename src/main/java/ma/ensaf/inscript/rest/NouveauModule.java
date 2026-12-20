package ma.ensaf.inscript.rest;

/** Le corps JSON d'un POST /modules. Integer (et non int) : un champ absent donne null, qu'on peut refuser. */
public record NouveauModule(String code, String intitule, String filiere, Integer semestre, Integer places) {
}
