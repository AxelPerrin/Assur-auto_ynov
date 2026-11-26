package fr.td.indemnisation;


import java.time.LocalDate;
import java.util.Objects;

/**
 * Indemnité proposée à l'assuré.
 *
 * @param contestation la contestation, ou null si l'assuré n'a pas contesté.
 *                     Elle est reportée sur toute nouvelle proposition (H9).
 */
public record MontantPropose(Montant indemnite, LocalDate date, Contestation contestation) {

    public MontantPropose {
        Objects.requireNonNull(indemnite);
        Objects.requireNonNull(date);
    }

    /** A11 : une seule contestation. */
    public MontantPropose contester(Contestation nouvelle) {
        if (contestation != null) {
            throw new ContestationRefusee("l'assuré peut contester le montant une seule fois");
        }
        return new MontantPropose(indemnite, date, Objects.requireNonNull(nouvelle));
    }
}
