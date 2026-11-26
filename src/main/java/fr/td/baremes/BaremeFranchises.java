package fr.td.baremes;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Barème des franchises, revu chaque année : une donnée, pas du code (priorité 2).
 * Il ne connaît ni la responsabilité ni le tiers : l'exception A6 est appliquée
 * par l'Indemnisation. Il n'a pas de ligne pour la garantie tiers : elle n'a pas de franchise (H22).
 */
public record BaremeFranchises(Periode periode, Map<Agrement, Map<Garantie, Franchise>> lignes) {

    public BaremeFranchises {
        Objects.requireNonNull(periode);
        lignes = Map.copyOf(lignes);
    }

    /** H14 : le barème applicable est celui en vigueur à la date du sinistre. */
    public static BaremeFranchises enVigueurLe(LocalDate date, List<BaremeFranchises> baremes) {
        return baremes.stream()
                .filter(b -> b.periode.contient(date))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("aucun barème en vigueur le " + date));
    }

    /** A5. */
    public Franchise franchisePour(Garantie garantie, Agrement agrement) {
        Franchise franchise = lignes.getOrDefault(agrement, Map.of()).get(garantie);
        if (franchise == null) {
            throw new IllegalArgumentException("le barème n'a pas de ligne pour la garantie " + garantie);
        }
        return franchise;
    }
}
