package fr.td.indemnisation;


import java.util.Objects;

/** Qui reçoit le versement : l'assuré, ou le réparateur agréé. */
public record Destinataire(Nom nom) {

    public Destinataire {
        Objects.requireNonNull(nom);
    }
}
