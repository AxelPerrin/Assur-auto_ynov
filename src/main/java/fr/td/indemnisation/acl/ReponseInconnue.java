package fr.td.indemnisation.acl;

/** Levée quand un système externe renvoie une valeur que l'ACL ne sait pas traduire (H15). */
public class ReponseInconnue extends RuntimeException {

    public ReponseInconnue(String message) {
        super(message);
    }
}
