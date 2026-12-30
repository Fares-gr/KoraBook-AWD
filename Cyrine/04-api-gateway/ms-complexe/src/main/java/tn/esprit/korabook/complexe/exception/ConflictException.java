package tn.esprit.korabook.complexe.exception;

/** Requête valide mais en conflit avec l'état actuel des données : HTTP 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
