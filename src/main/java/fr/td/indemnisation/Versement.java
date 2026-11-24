package fr.td.indemnisation;


import java.time.LocalDate;
import java.util.Objects;

/**
 * Le versement vu par l'Indemnisation : combien, à qui, quand, et dans quel délai.
 * Le versement vu par PaySûr est fr.td.versement.Versement : même mot, autre modèle.
 */
public record Versement(Montant indemnite, Destinataire destinataire, LocalDate date) {

    private static final JoursCalendaires DELAI = new JoursCalendaires(30);

    public Versement {
        Objects.requireNonNull(indemnite);
        Objects.requireNonNull(destinataire);
        Objects.requireNonNull(date);
    }

    /**
     * A16 : chez un réparateur agréé, l'indemnité va au garage.
     *
     * @param garage le garage de la facture, ou null
     */
    public static Versement pour(Montant indemnite, Assure assure, Garage garage, LocalDate date) {
        Nom nom = garage != null && garage.estAgree() ? garage.nom() : assure.nom();
        return new Versement(indemnite, new Destinataire(nom), date);
    }

    /** A10, H11, H19 : 30 jours calendaires après l'accord, même pour un virement refait. */
    public boolean estDansLeDelai(Accord accord) {
        return JoursCalendaires.entre(accord.date(), date).nombre() <= DELAI.nombre();
    }
}
