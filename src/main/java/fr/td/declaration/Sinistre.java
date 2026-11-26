package fr.td.declaration;


import java.time.LocalDate;
import java.util.Objects;

/**
 * Événement daté qui touche le véhicule.
 *
 * @param date le jour du sinistre ; pour un vol de nuit, le jour de sa découverte (H6)
 */
public record Sinistre(LocalDate date, Lieu lieu, Circonstances circonstances, Garantie garantie) {

    public Sinistre {
        Objects.requireNonNull(date);
        Objects.requireNonNull(lieu);
        Objects.requireNonNull(circonstances);
        Objects.requireNonNull(garantie);
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("un sinistre ne peut pas être daté dans le futur");
        }
    }
}
