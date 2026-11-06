package fr.td.domaine;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Barème des franchises, revu chaque année : une donnée, pas du code (priorité 2).
 * Il n'a pas de ligne pour la garantie tiers : c'est la question ouverte Q9.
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
                .orElseThrow(() -> new IndemniteRefusee("aucun barème en vigueur à la date du sinistre"));
    }

    /**
     * A5, A6.
     *
     * @param garage le garage, ou null s'il n'est pas connu : il n'est exigé qu'en bris de glace
     * @param tiers  le tiers identifié, ou null
     */
    public Franchise franchisePour(Garantie garantie, Garage garage,
                                   Responsabilite responsabilite, TiersIdentifie tiers) {
        if (responsabilite.estNonResponsable() && tiers != null) {
            return Franchise.AUCUNE;
        }
        if (garantie == Garantie.BRIS_DE_GLACE && garage == null) {
            throw new IndemniteRefusee("en bris de glace, la franchise dépend du garage");
        }
        Agrement agrement = garage != null ? garage.agree() : Agrement.NON_AGREE;
        Franchise franchise = lignes.getOrDefault(agrement, Map.of()).get(garantie);
        if (franchise == null) {
            throw new IndemniteRefusee("le barème n'a pas de ligne pour la garantie " + garantie);
        }
        return franchise;
    }
}
