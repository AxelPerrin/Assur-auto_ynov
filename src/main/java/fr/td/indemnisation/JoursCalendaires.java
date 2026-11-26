package fr.td.indemnisation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Nombre de jours, week-ends compris (A10, A12, A17, H11). */
public record JoursCalendaires(int nombre) {

    public JoursCalendaires {
        if (nombre < 0) {
            throw new IllegalArgumentException("un nombre de jours ne peut pas être négatif");
        }
    }

    public static JoursCalendaires entre(LocalDate debut, LocalDate fin) {
        return new JoursCalendaires((int) ChronoUnit.DAYS.between(debut, fin));
    }
}
