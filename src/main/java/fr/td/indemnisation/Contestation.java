package fr.td.indemnisation;

import java.time.LocalDate;
import java.util.Objects;

/** Contestation du montant proposé, permise une seule fois (A11). */
public record Contestation(LocalDate date, Demande contreExpertise) {

    public Contestation {
        Objects.requireNonNull(date);
        Objects.requireNonNull(contreExpertise);
    }
}
