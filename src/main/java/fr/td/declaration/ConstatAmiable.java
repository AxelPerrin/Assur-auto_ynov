package fr.td.declaration;

import java.util.Objects;

/**
 * Constat rempli par les deux conducteurs (A4).
 *
 * @param tiers le tiers identifié, ou null si aucun tiers n'est identifié
 */
public record ConstatAmiable(Responsabilite responsabilite, TiersIdentifie tiers) {

    public ConstatAmiable {
        Objects.requireNonNull(responsabilite, "un constat fixe une responsabilité");
    }
}
