package fr.td.acl;

import fr.td.domaine.CodeVei;
import fr.td.domaine.CoutReparation;
import fr.td.domaine.Montant;
import fr.td.domaine.RapportExpertise;
import fr.td.domaine.ValeurExpert;

/** ACL d'Expertis : ses champs structurés deviennent un RapportExpertise. */
public class TraducteurExpertis {

    /**
     * @param code le code d'Expertis : « VEI », ou vide si le véhicule est réparable
     */
    public RapportExpertise rapport(int valeurVehicule, int coutReparation, String code) {
        return new RapportExpertise(
                new ValeurExpert(new Montant(valeurVehicule)),
                new CoutReparation(new Montant(coutReparation)),
                codeVei(code));
    }

    /** H15 : un code inconnu est refusé, jamais deviné. */
    private CodeVei codeVei(String code) {
        if ("VEI".equals(code)) {
            return CodeVei.VEI;
        }
        if (code == null || code.isBlank()) {
            return CodeVei.SANS_VEI;
        }
        throw new ReponseInconnue("code Expertis inconnu : " + code);
    }
}
