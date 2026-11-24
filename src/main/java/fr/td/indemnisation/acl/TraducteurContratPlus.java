package fr.td.indemnisation.acl;

import fr.td.declaration.Conducteur;
import fr.td.declaration.Role;
import fr.td.indemnisation.Assure;
import fr.td.indemnisation.CoefficientBonusMalus;
import fr.td.indemnisation.ContratLu;
import fr.td.indemnisation.PeriodeCouverture;
import fr.td.indemnisation.Souscripteur;
import fr.td.indemnisation.ValeurDeclaree;
import fr.td.indemnisation.Vehicule;
import fr.td.indemnisation.Garantie;
import fr.td.indemnisation.Montant;
import fr.td.indemnisation.Nom;
import fr.td.indemnisation.Periode;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * ACL de ContratPlus : une police devient un ContratLu.
 * Le contexte Indemnisation ne voit jamais « police », « risque » ni les libellés de ContratPlus.
 */
public class TraducteurContratPlus {

    public ContratLu contrat(PoliceContratPlus police) {
        Set<Conducteur> conducteurs = police.conducteursDesignes().stream()
                .map(nom -> new Conducteur(new fr.td.declaration.Nom(nom), Role.PRINCIPAL))
                .collect(Collectors.toSet());
        Assure assure = new Assure(new Nom(police.assure()));
        return new ContratLu(
                new Vehicule(police.risque()),
                new Souscripteur(new Nom(police.souscripteur())),
                assure,
                police.garanties().stream().map(this::garantie).collect(Collectors.toSet()),
                new PeriodeCouverture(police.dateEffet(), police.dateFin(),
                        police.suspensions().stream().map(s -> new Periode(s[0], s[1])).toList()),
                police.dateEffet(),
                conducteurs,
                new ValeurDeclaree(new Montant(police.valeurDeclaree())),
                new CoefficientBonusMalus(police.coefficient()));
    }

    /** H15 : un libellé inconnu est refusé, jamais deviné. */
    private Garantie garantie(String libelle) {
        return switch (libelle) {
            case "TIERS" -> Garantie.TIERS;
            case "VOL" -> Garantie.VOL;
            case "BRIS DE GLACE" -> Garantie.BRIS_DE_GLACE;
            case "TOUS RISQUES" -> Garantie.TOUS_RISQUES;
            default -> throw new ReponseInconnue("garantie ContratPlus inconnue : " + libelle);
        };
    }
}
