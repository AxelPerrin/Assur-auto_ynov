package fr.td.voletfraude;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Sinistres d'un contrat, hors dossier en cours (A12, A18). */
public record HistoriqueSinistres(List<Ligne> sinistres) {

    /** Un sinistre du contrat : sa date, et s'il a été classé sans suite. */
    public record Ligne(LocalDate dateSinistre, boolean classeSansSuite) {

        public Ligne {
            Objects.requireNonNull(dateSinistre);
        }
    }

    public HistoriqueSinistres {
        sinistres = List.copyOf(Objects.requireNonNull(sinistres));
    }

    /** H1 : tous les sinistres des 12 mois avant la date comptent, sauf les classés sans suite (A18). */
    public int compterSur12Mois(LocalDate date) {
        LocalDate debut = date.minusMonths(12);
        return (int) sinistres.stream()
                .filter(l -> !l.classeSansSuite())
                .filter(l -> !l.dateSinistre().isBefore(debut) && l.dateSinistre().isBefore(date))
                .count();
    }
}
