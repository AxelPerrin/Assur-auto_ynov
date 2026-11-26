package fr.td.indemnisation;

/** Somme d'argent en euros. Les centimes de PaySûr restent hors du modèle. */
public record Montant(int euros) {

    public static final Montant ZERO = new Montant(0);

    public Montant {
        if (euros < 0) {
            throw new IllegalArgumentException("un montant ne peut pas être négatif");
        }
    }

    public boolean superieurA(Montant autre) {
        return euros > autre.euros;
    }

    public Montant moins(Montant autre) {
        return new Montant(Math.max(0, euros - autre.euros));
    }

    /** Moitié arrondie à l'euro inférieur : on ne paie jamais plus (priorité 1). */
    public Montant moitie() {
        return new Montant(euros / 2);
    }
}
