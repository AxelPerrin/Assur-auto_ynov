package fr.td.voletfraude;


import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** Alerte de fraude (A12). */
public record SuspicionFraude(MotifSuspicion motif, LocalDate date) {

    public SuspicionFraude {
        Objects.requireNonNull(motif, "une suspicion de fraude a un motif");
        Objects.requireNonNull(date);
    }

    /**
     * A12 : moins de 15 jours calendaires entre la souscription et le sinistre (H11),
     * ou 3e sinistre en 12 mois : avec 2 sinistres déjà comptés, celui-ci est le 3e (H1).
     */
    public static Optional<SuspicionFraude> evaluer(LocalDate souscription, LocalDate dateSinistre,
                                                    HistoriqueSinistres historique, LocalDate date) {
        if (JoursCalendaires.entre(souscription, dateSinistre).nombre() < 15) {
            return Optional.of(new SuspicionFraude(MotifSuspicion.SOUSCRIPTION_RECENTE, date));
        }
        if (historique.compterSur12Mois(dateSinistre) >= 2) {
            return Optional.of(new SuspicionFraude(MotifSuspicion.TROISIEME_SINISTRE, date));
        }
        return Optional.empty();
    }
}
