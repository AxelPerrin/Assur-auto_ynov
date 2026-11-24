package fr.td.versement;

import fr.td.indemnisation.DossierSinistre;

/**
 * Policy : quand PaySûr donne le résultat d'un virement, alors l'annoncer au dossier sinistre.
 * Un virement rejeté est à refaire ; un virement confirmé permet la clôture (H20).
 */
public class SuiviDuVirement {

    public void quand(Versement versement, DossierSinistre dossier) {
        if (!versement.dossier().equals(dossier.id())) {
            throw new IllegalArgumentException("le virement concerne un autre dossier");
        }
        switch (versement.resultat()) {
            case REJETE -> dossier.enregistrerVirementRejete();
            case CONFIRME -> dossier.enregistrerVirementConfirme();
            case EN_ATTENTE -> { }
        }
    }
}
