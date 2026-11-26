package fr.td.indemnisation.acl;

import java.time.LocalDate;
import java.util.List;

/**
 * Ce que ContratPlus envoie, avec ses mots : police, risque, avenant.
 * Le format exact n'est pas dans le dossier client : c'est l'hypothèse H16.
 * Cette classe et TraducteurContratPlus sont les deux seules à changer si le format change.
 *
 * @param risque     le véhicule assuré
 * @param garanties  les libellés des garanties, après avenants
 * @param suspensions les périodes de suspension de la police, [début, fin]
 */
public record PoliceContratPlus(String numeroPolice,
                                String risque,
                                String souscripteur,
                                String assure,
                                List<String> garanties,
                                LocalDate dateEffet,
                                LocalDate dateFin,
                                List<LocalDate[]> suspensions,
                                List<String> conducteursDesignes,
                                int valeurDeclaree,
                                double coefficient) {
}
