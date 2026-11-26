package fr.td.indemnisation;


import java.time.LocalDate;
import java.util.Objects;

/** Événement : l'indemnité est versée (A10, A16). Le contexte Versement en a besoin pour PaySûr. */
public record IndemniteVersee(DossierSinistreId dossier, Montant indemnite, Destinataire destinataire,
                              LocalDate date) {

    public IndemniteVersee {
        Objects.requireNonNull(dossier);
        Objects.requireNonNull(indemnite);
        Objects.requireNonNull(destinataire);
        Objects.requireNonNull(date);
    }
}
