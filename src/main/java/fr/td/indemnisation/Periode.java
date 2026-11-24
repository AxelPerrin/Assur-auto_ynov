package fr.td.indemnisation;

import java.time.LocalDate;
import java.util.Objects;

/** Deux dates, bornes comprises. */
public record Periode(LocalDate debut, LocalDate fin) {

    public Periode {
        Objects.requireNonNull(debut);
        Objects.requireNonNull(fin);
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("une période finit après son début");
        }
    }

    public boolean contient(LocalDate date) {
        return !date.isBefore(debut) && !date.isAfter(fin);
    }
}
