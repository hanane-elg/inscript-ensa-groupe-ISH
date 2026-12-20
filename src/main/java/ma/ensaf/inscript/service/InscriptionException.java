package ma.ensaf.inscript.service;

import jakarta.ejb.ApplicationException;

/**
 * Une règle métier (R1 à R4) est refusée. Le message est fait pour être affiché.
 * @ApplicationException : l'exception arrive TELLE QUELLE à la servlet (sans être enveloppée dans une
 * EJBException), et rollback = true annule la transaction en cours.
 */
@ApplicationException(rollback = true)
public class InscriptionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InscriptionException(String message) {
        super(message);
    }
}
