package ma.ensaf.inscript.rest;

/** Le corps JSON d'un POST /inscriptions. */
public record DemandeInscription(String cne, String code) {
}
