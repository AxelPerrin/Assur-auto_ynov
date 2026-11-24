package fr.td.indemnisation;


import java.time.LocalDate;
import java.util.Objects;

/** Document du garage, avec sa date de réception (H7, H8). */
public record Facture(Montant montant, Garage garage, LocalDate date) {

    public Facture {
        Objects.requireNonNull(montant, "une facture a un montant");
        Objects.requireNonNull(garage);
        Objects.requireNonNull(date);
    }
}
