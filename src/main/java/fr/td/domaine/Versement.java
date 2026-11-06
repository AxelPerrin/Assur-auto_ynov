package fr.td.domaine;

import java.time.LocalDate;
import java.util.Objects;

/** Paiement de l'indemnité par PaySûr, qui n'est pas codé ici. */
public record Versement(Montant indemnite, Destinataire destinataire, LocalDate date,
                        ResultatVersement resultat) {

    private static final JoursCalendaires DELAI = new JoursCalendaires(30);

    public Versement {
        Objects.requireNonNull(indemnite);
        Objects.requireNonNull(destinataire);
        Objects.requireNonNull(date);
        Objects.requireNonNull(resultat);
    }

    /**
     * A16 : chez un réparateur agréé, l'indemnité va au garage.
     *
     * @param garage le garage de la facture, ou null
     */
    public static Versement pour(Montant indemnite, Assure assure, Garage garage, LocalDate date) {
        Nom nom = garage != null && garage.estAgree() ? garage.nom() : assure.nom();
        return new Versement(indemnite, new Destinataire(nom), date, ResultatVersement.EN_ATTENTE);
    }

    public Versement avecResultat(ResultatVersement nouveau) {
        return new Versement(indemnite, destinataire, date, nouveau);
    }

    /** A10, H11 : 30 jours calendaires après l'accord. */
    public boolean estDansLeDelai(Accord accord) {
        return JoursCalendaires.entre(accord.date(), date).nombre() <= DELAI.nombre();
    }
}
