package ma.ensaf.inscript.dao;

/** Une erreur d'accès aux données. Non vérifiée : une servlet n'a pas à connaître SQLException. */
public class DaoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
