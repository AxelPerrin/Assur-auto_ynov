package fr.td.indemnisation;

/** Véhicule couvert par le contrat (A1). */
public record Vehicule(String designation) {

    public Vehicule {
        if (designation == null || designation.isBlank()) {
            throw new IllegalArgumentException("un contrat couvre un véhicule");
        }
    }
}
