package fr.td.domaine;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Sinistres d'un contrat, hors dossier en cours (A12, A18). */
public record HistoriqueSinistres(List<Ligne> sinistres) {

    /** Un sinistre du contrat et l'état de son dossier. */
    public record Ligne(Sinistre sinistre, EtatDossier etat) {

        public Ligne {
            Objects.requireNonNull(sinistre);
            Objects.requireNonNull(etat);
        }
    }

    public HistoriqueSinistres {
        sinistres = List.copyOf(Objects.requireNonNull(sinistres));
    }

    /** H1 : tous les sinistres des 12 mois avant la date comptent, sauf les classés sans suite. */
    public int compterSur12Mois(LocalDate date) {
        LocalDate debut = date.minusMonths(12);
        return (int) sinistres.stream()
                .filter(l -> l.etat() != EtatDossier.CLASSE_SANS_SUITE)
                .filter(l -> !l.sinistre().date().isBefore(debut) && l.sinistre().date().isBefore(date))
                .count();
    }
}
