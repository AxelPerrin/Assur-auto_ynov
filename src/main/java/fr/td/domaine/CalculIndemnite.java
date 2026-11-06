package fr.td.domaine;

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
            cout = rapport.estIrreparable() ? rapport.valeur().montant() : rapport.cout().montant();
        } else if (facture != null) {
            cout = facture.montant();
        } else {
            throw new IndemniteRefusee("sans facture ni valeur expert, aucun montant n'est proposé");
        }
        if (garantie != Garantie.TIERS) {
            return cout;
        }
        if (responsabilite == null) {
            throw new IndemniteRefusee("la responsabilité n'est pas fixée");
        }
        return responsabilite.partNonResponsable(cout);
    }

    /** A5, A6, H13. H14 : le barème en vigueur à la date du sinistre. */
    public Franchise franchise(Sinistre sinistre, Garage garage, Responsabilite responsabilite,
                               TiersIdentifie tiers, List<BaremeFranchises> baremes) {
        if (responsabilite == null) {
            throw new IndemniteRefusee("la responsabilité n'est pas fixée");
        }
        return BaremeFranchises.enVigueurLe(sinistre.date(), baremes)
                .franchisePour(sinistre.garantie(), garage, responsabilite, tiers);
    }

    public Montant indemnite(Montant base, Franchise franchise) {
        return base.moins(franchise.enMontant());
    }
}
