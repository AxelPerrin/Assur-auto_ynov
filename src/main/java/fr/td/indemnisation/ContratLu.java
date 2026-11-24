package fr.td.indemnisation;

import fr.td.declaration.Conducteur;
import fr.td.declaration.Sinistre;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Set;

/**
 * Copie en lecture d'un contrat de ContratPlus, simulée dans les vérifications.
 * Le contrat lui-même reste hors du modèle.
 */
public record ContratLu(Vehicule vehicule,
                        Souscripteur souscripteur,
                        Assure assure,
                        Set<Garantie> garanties,
                        PeriodeCouverture couverture,
                        LocalDate souscription,
                        Set<Conducteur> conducteurs,
                        ValeurDeclaree valeur,
                        CoefficientBonusMalus coefficient) {

    public ContratLu {
        Objects.requireNonNull(vehicule, "un contrat couvre un véhicule");
        Objects.requireNonNull(souscripteur);
        Objects.requireNonNull(assure);
        Objects.requireNonNull(couverture);
        Objects.requireNonNull(souscription);
        Objects.requireNonNull(valeur);
        Objects.requireNonNull(coefficient);
        garanties = Set.copyOf(garanties);
        conducteurs = Set.copyOf(conducteurs);
        if (!garanties.contains(Garantie.TIERS)) {
            throw new IllegalArgumentException("la garantie tiers est obligatoire");
        }
    }

    /** A3, A17. */
    public boolean actifLe(LocalDate date) {
        return couverture.contient(date);
    }

    /** A3 : contrat actif à la date du sinistre et garantie souscrite. */
    public boolean couvre(Sinistre sinistre) {
        return actifLe(sinistre.date()) && garanties.contains(Garantie.depuis(sinistre.garantie()));
    }

    /** H3 : le conducteur ne décide pas de la couverture, il est seulement comparé. */
    public boolean aDeclare(Conducteur conducteur) {
        return conducteurs.stream().anyMatch(c -> c.nom().equals(conducteur.nom()));
    }
}
