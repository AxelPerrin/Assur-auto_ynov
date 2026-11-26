package fr.td.indemnisation;

import fr.td.baremes.Agrement;
import fr.td.baremes.BaremeFranchises;
import fr.td.baremes.Franchise;
import fr.td.declaration.Responsabilite;
import fr.td.declaration.Sinistre;
import fr.td.declaration.TiersIdentifie;
import fr.td.expertise.RapportExpertise;

import java.util.List;

/**
 * Domain service : le calcul de l'indemnité (A5, A6, A8, A9, H7, H13, H14).
 * Il croise le dossier, le rapport d'expertise, la facture et le barème :
 * aucun de ces objets ne possède le tout. Il ne garde aucun état.
 */
public class CalculIndemnite {

    /**
     * Indemnité avant franchise. A8 : plafond de la valeur expert. A9 : part non responsable
     * en garantie tiers. H7 : sans expertise, la facture.
     *
     * @param rapport le rapport d'expertise, ou null
     * @param facture la facture, ou null
     */
    public Montant base(Garantie garantie, Responsabilite responsabilite,
                        RapportExpertise rapport, Facture facture) {
        Montant cout;
        if (rapport != null) {
            fr.td.expertise.Montant retenu =
                    rapport.estIrreparable() ? rapport.valeur().montant() : rapport.cout().montant();
            cout = new Montant(retenu.euros());
        } else if (facture != null) {
            cout = facture.montant();
        } else {
            throw new IndemniteRefusee("sans facture ni valeur expert, aucun montant n'est proposé");
        }
        if (garantie != Garantie.TIERS) {
            return cout;
        }
        exigerResponsabilite(responsabilite);
        return switch (responsabilite.pourcentage()) {
            case 100 -> Montant.ZERO;
            case 50 -> cout.moitie();
            default -> cout;
        };
    }

    /**
     * A5 : le barème en vigueur à la date du sinistre (H14). A6 : aucune franchise à 0 %
     * avec un tiers identifié. H13 : à 50 %, la franchise reste entière.
     * H22 : la garantie tiers seule n'a pas de franchise, A5 n'en prévoit pas.
     *
     * @param garage le garage, ou null s'il n'est pas connu : exigé seulement en bris de glace
     * @param tiers  le tiers identifié, ou null
     */
    public Franchise franchise(Sinistre sinistre, Garage garage, Responsabilite responsabilite,
                               TiersIdentifie tiers, List<BaremeFranchises> baremes) {
        exigerResponsabilite(responsabilite);
        if (responsabilite.estNonResponsable() && tiers != null) {
            return Franchise.AUCUNE;
        }
        Garantie garantie = Garantie.depuis(sinistre.garantie());
        if (garantie == Garantie.TIERS) {
            return Franchise.AUCUNE;
        }
        if (garantie == Garantie.BRIS_DE_GLACE && garage == null) {
            throw new IndemniteRefusee("en bris de glace, la franchise dépend du garage");
        }
        Agrement agrement = garage != null ? garage.agree() : Agrement.NON_AGREE;
        try {
            return BaremeFranchises.enVigueurLe(sinistre.date(), baremes)
                    .franchisePour(garantie.versBaremes(), agrement);
        } catch (IllegalArgumentException absente) {
            throw new IndemniteRefusee(absente.getMessage());
        }
    }

    public Montant indemnite(Montant base, Franchise franchise) {
        return base.moins(new Montant(franchise.enMontant().euros()));
    }

    private static void exigerResponsabilite(Responsabilite responsabilite) {
        if (responsabilite == null) {
            throw new IndemniteRefusee("la responsabilité n'est pas fixée");
        }
    }
}
