package fr.td.domaine;

import java.time.LocalDate;
import java.util.Objects;

/** Alerte de fraude (A12). */
public record SuspicionFraude(MotifSuspicion motif, LocalDate date) {

    public SuspicionFraude {
        Objects.requireNonNull(motif, "une suspicion de fraude a un motif");
        Objects.requireNonNull(date);
    }
}
