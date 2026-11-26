package fr.td.versement.acl;

import fr.td.versement.Montant;
import fr.td.versement.ResultatVersement;


/** ACL de PaySûr : ses codes et ses centimes s'arrêtent ici. */
public class TraducteurPaySur {

    /** H15 : un code inconnu est refusé, jamais deviné. */
    public ResultatVersement resultat(String code) {
        if ("SENT".equals(code)) {
            return ResultatVersement.CONFIRME;
        }
        if ("REJECTED_IBAN".equals(code)) {
            return ResultatVersement.REJETE;
        }
        throw new ReponseInconnue("code PaySûr inconnu : " + code);
    }

    /** Le modèle compte en euros entiers : un reste de centimes est refusé, pas arrondi. */
    public Montant montant(long centimes) {
        if (centimes < 0 || centimes % 100 != 0) {
            throw new ReponseInconnue("montant PaySûr non traduisible : " + centimes);
        }
        return new Montant(Math.toIntExact(centimes / 100));
    }
}
