package ma.ensaf.inscript.rest;

/** Toute erreur de l'API se répond en JSON : {"erreur": "..."}. */
public record Erreur(String erreur) {
}
