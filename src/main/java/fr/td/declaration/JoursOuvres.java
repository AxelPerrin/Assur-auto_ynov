package fr.td.declaration;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Nombre de jours ouvrés (A2). Le calendrier des jours fériés manque au dossier client :
 * seuls le samedi et le dimanche sont exclus.
 */
public record JoursOuvres(int nombre) {

    public JoursOuvres {
        if (nombre < 0) {
            throw new IllegalArgumentException("un nombre de jours ne peut pas être négatif");
        }
    }

    /** H6 : le jour de départ n'est pas compté, la date de fin l'est. */
    public static JoursOuvres entre(LocalDate debut, LocalDate fin) {
        int nombre = 0;
        for (LocalDate jour = debut.plusDays(1); !jour.isAfter(fin); jour = jour.plusDays(1)) {
            if (jour.getDayOfWeek() != DayOfWeek.SATURDAY && jour.getDayOfWeek() != DayOfWeek.SUNDAY) {
                nombre++;
            }
        }
        return new JoursOuvres(nombre);
    }

    public boolean depasse(JoursOuvres autre) {
        return nombre > autre.nombre;
    }
}
