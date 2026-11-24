package fr.td.indemnisation;


import java.util.Objects;

/** Événement : la couverture du sinistre est vérifiée (A3). */
public record CouvertureVerifiee(DossierSinistreId dossier) {

    public CouvertureVerifiee {
        Objects.requireNonNull(dossier);
    }
}
