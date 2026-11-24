package fr.td.versement;

import fr.td.indemnisation.IndemniteVersee;
import fr.td.indemnisation.DossierSinistreId;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Le versement vu par le contexte Versement : un virement confié à PaySûr, et son résultat.
 * Il partage DossierSinistreId avec fr.td.indemnisation.Versement, pas l'objet.
 */
public record Versement(DossierSinistreId dossier, Montant indemnite, Nom destinataire, LocalDate date,
                        ResultatVersement resultat) {

    public Versement {
        Objects.requireNonNull(dossier);
        Objects.requireNonNull(indemnite);
        Objects.requireNonNull(destinataire);
        Objects.requireNonNull(date);
        Objects.requireNonNull(resultat);
    }

    public static Versement depuis(IndemniteVersee evenement) {
        return new Versement(evenement.dossier(), new Montant(evenement.indemnite().euros()),
                new Nom(evenement.destinataire().nom().valeur()), evenement.date(), ResultatVersement.EN_ATTENTE);
    }

    public Versement avecResultat(ResultatVersement nouveau) {
        return new Versement(dossier, indemnite, destinataire, date, nouveau);
    }
}
