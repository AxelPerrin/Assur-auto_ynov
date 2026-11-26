package fr.td.declaration;


import java.time.LocalDate;
import java.util.Objects;

/**
 * Acte qui déclare un sinistre (A2).
 *
 * @param constat le constat amiable, ou null s'il n'y en a pas
 */
public record Declaration(LocalDate date, Canal canal, Photos photos, ConstatAmiable constat,
                          Conducteur conducteur, Retard retard) {

    private static final JoursOuvres DELAI_VOL = new JoursOuvres(2);
    private static final JoursOuvres DELAI_GENERAL = new JoursOuvres(5);

    public Declaration {
        Objects.requireNonNull(date);
        Objects.requireNonNull(canal);
        Objects.requireNonNull(photos);
        Objects.requireNonNull(conducteur);
        Objects.requireNonNull(retard);
    }

    /** A2 : le retard est calculé et noté, la déclaration n'est jamais refusée. */
    public static Declaration de(Sinistre sinistre, LocalDate date, Canal canal, Photos photos,
                                 ConstatAmiable constat, Conducteur conducteur) {
        JoursOuvres delai = sinistre.garantie() == Garantie.VOL ? DELAI_VOL : DELAI_GENERAL;
        Retard retard = new Retard(JoursOuvres.entre(sinistre.date(), date), delai);
        return new Declaration(date, canal, photos, constat, conducteur, retard);
    }
}
