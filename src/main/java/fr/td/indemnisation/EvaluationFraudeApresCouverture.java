package fr.td.indemnisation;

import fr.td.voletfraude.HistoriqueSinistres;
import fr.td.voletfraude.SuspicionFraude;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Policy : quand la couverture est vérifiée, alors évaluer la suspicion de fraude.
 * Elle enchaîne seulement : A12 est décidée par SuspicionFraude (Vol et fraude).
 */
public class EvaluationFraudeApresCouverture {

    public Optional<SuspicionFraude> quand(CouvertureVerifiee evenement, DossierSinistre dossier,
                                           ContratLu contrat, HistoriqueSinistres historique,
                                           LocalDate date) {
        Objects.requireNonNull(evenement);
        if (!evenement.dossier().equals(dossier.id())) {
            throw new IllegalArgumentException("l'événement concerne un autre dossier");
        }
        dossier.evaluerSuspicionFraude(contrat, historique, date);
        return Optional.ofNullable(dossier.suspicion());
    }
}
