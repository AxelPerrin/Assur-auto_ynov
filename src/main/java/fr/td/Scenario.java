package fr.td;

import fr.td.baremes.*;
import fr.td.declaration.*;
import fr.td.expertise.*;
import fr.td.indemnisation.*;
import fr.td.indemnisation.DossierSinistreId;
import fr.td.indemnisation.Garantie;
import fr.td.indemnisation.JoursCalendaires;
import fr.td.indemnisation.Montant;
import fr.td.indemnisation.Nom;
import fr.td.indemnisation.Periode;
import fr.td.voletfraude.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Rejeu des cinq situations vécues, au même résultat que la section 8.1 du dossier.
 * Sans facture ni valeur expert, le modèle s'arrête avant le chiffre.
 * Les dates exactes sont simulées : le récit ne donne que les jours.
 *
 * Lancer : clic droit sur Scenario.java > Run 'Scenario.main()'.
 */
public class Scenario {

    static final GestionnaireId GESTIONNAIRE = new GestionnaireId("G-REY");
    static final Conducteur CONDUCTEUR = new Conducteur(new fr.td.declaration.Nom("Conducteur principal"), Role.PRINCIPAL);
    static final Photos PHOTOS = new Photos(List.of());
    static final List<BaremeFranchises> BAREMES = List.of(bareme());

    public static void main(String[] args) {
        roux();
        diallo();
        lambert();
        perrin();
        caron();
        System.out.println();
        System.out.println("Non jouable dans le modèle : bonus-malus (A13, A14, orphelines).");
    }

    static void roux() {
        titre("Le pare-brise de Mme Roux");
        LocalDate mardi = LocalDate.of(2025, 3, 4);
        DossierSinistre dossier = dossier("D-ROUX", Garantie.BRIS_DE_GLACE, mardi, mardi, null);
        dossier.verifierCouverture(contrat("Mme Roux", LocalDate.of(2020, 1, 1)));
        Garage saumur = new Garage(new Nom("Réparateur agréé de Saumur"), Agrement.AGREE);
        dossier.enregistrerFacture(new Facture(new Montant(620), saumur, mardi.plusDays(2)));
        dossier.proposerIndemnite(BAREMES, mardi.plusDays(2));
        System.out.println("  Accord : " + dossier.accord().origine() + " (H8)");
        dossier.verser(new Assure(new Nom("Mme Roux")), mardi.plusDays(2));
        System.out.println("  " + dossier.versement().indemnite().euros() + " € versés à "
                + dossier.versement().destinataire().nom().valeur() + " (A16)");
    }

    static void diallo() {
        titre("L'accrochage de M. Diallo");
        LocalDate jour = LocalDate.of(2025, 1, 15);
        ConstatAmiable constat = new ConstatAmiable(new Responsabilite(50),
                new TiersIdentifie(new fr.td.declaration.Nom("Autre conducteur")));
        DossierSinistre dossier = dossier("D-DIALLO", Garantie.TOUS_RISQUES, jour, jour, constat);
        dossier.verifierCouverture(contrat("M. Diallo", LocalDate.of(2020, 3, 1)));
        dossier.fixerResponsabilite(jour);
        dossier.estimerDommages(new DommagesEstimes(new Montant(900)));
        System.out.println("  Responsabilité : " + dossier.responsabilite().pourcentage() + " % (A4)");
        System.out.println("  Expertise obligatoire : " + dossier.expertiseObligatoire() + " (A7)");
        System.out.println("  Franchise : " + dossier.franchiseApplicable(BAREMES).enMontant().euros()
                + " € (A5, H13)");
        arretAvantLeChiffre(dossier);
    }

    static void lambert() {
        titre("La Clio de M. Lambert");
        LocalDate jour = LocalDate.of(2025, 3, 3);
        DossierSinistre dossier = dossier("D-LAMBERT", Garantie.TOUS_RISQUES, jour, jour, null);
        dossier.verifierCouverture(contrat("M. Lambert", LocalDate.of(2020, 1, 1)));
        dossier.fixerResponsabilite(new Responsabilite(100), jour);
        dossier.estimerDommages(new DommagesEstimes(new Montant(4800)));
        dossier.missionnerExpert();
        dossier.enregistrerExpertise(new RapportExpertise(new ValeurExpert(new fr.td.expertise.Montant(3200)),
                new CoutReparation(new fr.td.expertise.Montant(4800)), CodeVei.VEI));
        System.out.println("  Montant proposé : " + dossier.proposerIndemnite(BAREMES, jour).euros()
                + " € (A5, A8)");
        dossier.contesterMontant(jour.plusDays(1), Demande.DEMANDEE);
        System.out.println("  État : " + dossier.etat() + " (A11). Sans contre-expertise, arrêt ici.");
    }

    static void perrin() {
        titre("Le vol de Mme Perrin");
        LocalDate samedi = LocalDate.of(2025, 3, 8);
        LocalDate mercredi = LocalDate.of(2025, 3, 12);
        DossierSinistre dossier = dossier("D-PERRIN", Garantie.VOL, samedi, mercredi, null);
        dossier.verifierCouverture(contrat("Mme Perrin", LocalDate.of(2020, 1, 1)));
        System.out.println("  Retard noté : " + dossier.declaration().retard().estConstate()
                + ", état " + dossier.etat() + " (A2, H6)");
        System.out.println("  Franchise : " + dossier.franchiseApplicable(BAREMES).enMontant().euros()
                + " € (A5, H12)");
        System.out.println("  Voiture retrouvée abîmée : même dossier " + dossier.id().valeur() + " (H5)");
        arretAvantLeChiffre(dossier);
    }

    static void caron() {
        titre("Le contrat tout neuf de M. Caron");
        LocalDate souscription = LocalDate.of(2025, 3, 2);
        LocalDate le14 = LocalDate.of(2025, 3, 14);
        ConstatAmiable constat = new ConstatAmiable(new Responsabilite(0),
                new TiersIdentifie(new fr.td.declaration.Nom("Autre conducteur")));
        ContratLu contrat = contrat("M. Caron", souscription);
        DossierSinistre dossier = dossier("D-CARON", Garantie.TOUS_RISQUES, le14, le14, constat);
        CouvertureVerifiee verifiee = dossier.verifierCouverture(contrat);
        dossier.fixerResponsabilite(le14);
        dossier.estimerDommages(new DommagesEstimes(new Montant(1200)));
        new EvaluationFraudeApresCouverture()
                .quand(verifiee, dossier, contrat, new HistoriqueSinistres(List.of()), le14);
        System.out.println("  État : " + dossier.etat() + ", motif " + dossier.suspicion().motif() + " (A12, H11)");
        System.out.println("  Gestionnaire : " + dossier.gestionnaire().valeur() + " (H10)");
        System.out.println("  Franchise : " + dossier.franchiseApplicable(BAREMES).enMontant().euros() + " € (A6)");
        System.out.println("  Expertise obligatoire : " + dossier.expertiseObligatoire() + " (A7)");
        arretAvantLeChiffre(dossier);
    }

    static void arretAvantLeChiffre(DossierSinistre dossier) {
        try {
            dossier.proposerIndemnite(BAREMES, LocalDate.of(2025, 3, 20));
            System.out.println("  ERREUR DE MODÈLE : le montant aurait dû être refusé.");
        } catch (RuntimeException refus) {
            System.out.println("  Arrêt avant le chiffre : " + refus.getMessage());
        }
    }

    static void titre(String texte) {
        System.out.println();
        System.out.println("=== " + texte + " ===");
    }

    static DossierSinistre dossier(String id, Garantie garantie, LocalDate date,
                                   LocalDate dateDeclaration, ConstatAmiable constat) {
        Sinistre sinistre = new Sinistre(date, new Lieu("Lieu du récit"), new Circonstances("Récit"),
                fr.td.declaration.Garantie.valueOf(garantie.name()));
        DossierSinistre dossier = new DossierSinistre(new DossierSinistreId(id), sinistre, GESTIONNAIRE);
        dossier.enregistrerDeclaration(Declaration.de(sinistre, dateDeclaration, Canal.EN_LIGNE,
                PHOTOS, constat, CONDUCTEUR));
        return dossier;
    }

    static ContratLu contrat(String nom, LocalDate souscription) {
        Assure assure = new Assure(new Nom(nom));
        return new ContratLu(new Vehicule("Véhicule de " + nom), new Souscripteur(assure.nom()), assure,
                Set.of(Garantie.values()),
                new PeriodeCouverture(souscription, LocalDate.of(2030, 12, 31), List.of()),
                souscription, Set.of(CONDUCTEUR),
                new ValeurDeclaree(new Montant(5000)), new CoefficientBonusMalus(1.0));
    }

    static BaremeFranchises bareme() {
        Franchise tousRisques = new Franchise(new fr.td.baremes.Montant(300));
        Franchise vol = new Franchise(new fr.td.baremes.Montant(500));
        return new BaremeFranchises(new fr.td.baremes.Periode(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)),
                Map.of(Agrement.AGREE, Map.of(fr.td.baremes.Garantie.TOUS_RISQUES, tousRisques,
                                fr.td.baremes.Garantie.VOL, vol, fr.td.baremes.Garantie.BRIS_DE_GLACE, Franchise.AUCUNE),
                        Agrement.NON_AGREE, Map.of(fr.td.baremes.Garantie.TOUS_RISQUES, tousRisques,
                                fr.td.baremes.Garantie.VOL, vol,
                                fr.td.baremes.Garantie.BRIS_DE_GLACE, new Franchise(new fr.td.baremes.Montant(100)))));
    }
}
