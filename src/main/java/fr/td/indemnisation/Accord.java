package fr.td.indemnisation;

import java.time.LocalDate;
import java.util.Objects;

/** Accord sur le montant : point de départ des 30 jours de A10. Le silence n'en est pas un (H2). */
public record Accord(LocalDate date, OrigineAccord origine) {

    public Accord {
        Objects.requireNonNull(date);
        Objects.requireNonNull(origine);
    }
}
