package fr.td.indemnisation;


import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Dates où le contrat est actif, hors suspensions du contrat (A3, A17). */
public record PeriodeCouverture(LocalDate debut, LocalDate fin, List<Periode> suspensions) {

    public PeriodeCouverture {
        new Periode(debut, fin);
        suspensions = List.copyOf(Objects.requireNonNull(suspensions));
    }

    public boolean contient(LocalDate date) {
        return new Periode(debut, fin).contient(date)
                && suspensions.stream().noneMatch(s -> s.contient(date));
    }
}
