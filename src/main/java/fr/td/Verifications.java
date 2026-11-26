package fr.td;

import static fr.td.Verificateur.*;

import fr.td.baremes.*;
import fr.td.declaration.*;
import fr.td.expertise.*;
import fr.td.expertise.acl.TraducteurExpertis;
import fr.td.indemnisation.*;
import fr.td.indemnisation.acl.PoliceContratPlus;
import fr.td.indemnisation.acl.TraducteurContratPlus;
import fr.td.indemnisation.DossierSinistreId;
import fr.td.indemnisation.Garantie;
import fr.td.indemnisation.JoursCalendaires;
import fr.td.indemnisation.Montant;
import fr.td.indemnisation.Nom;
import fr.td.indemnisation.Periode;
import fr.td.versement.ResultatVersement;
import fr.td.versement.SuiviDuVirement;
import fr.td.versement.acl.TraducteurPaySur;
import fr.td.voletfraude.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Vérifications des règles A1 à A18, des hypothèses H1 à H22, des événements EV1 et EV2,
 * des ACL et des scénarios SC1 à SC3 du dossier de modélisation.
 * Un package par contexte, sans classe partagée : chaque contexte traduit ce qu'il reçoit.
 * A14 n'a pas de vérification : la règle est orpheline. A13 ne garde que ses bornes.
 * ContratPlus, Expertis et PaySûr sont simulés par de simples valeurs.
 */
public class Verifications {

    static final LocalDate MARDI = LocalDate.of(2025, 3, 4);
    static final LocalDate JEUDI = LocalDate.of(2025, 3, 6);
    static final GestionnaireId REY = new GestionnaireId("G-REY");
    static final Assure ASSURE = new Assure(new Nom("Assuré de test"));
    static final Garage AGREE = new Garage(new Nom("Réparateur de Saumur"), Agrement.AGREE);
    static final Garage AUTRE = new Garage(new Nom("Autre garage"), Agrement.NON_AGREE);
    static final TiersIdentifie TIERS = new TiersIdentifie(new fr.td.declaration.Nom("Autre conducteur"));
    static final Conducteur CONDUCTEUR = new Conducteur(new fr.td.declaration.Nom("Conducteur principal"), Role.PRINCIPAL);
    static final List<BaremeFranchises> BAREMES = List.of(bareme(2024, 300), bareme(2025, 300));

    public static void main(String[] args) {

        titre("Entités : égalité sur l'identifiant");
        verifier("Entité", "deux dossiers de même identifiant sont égaux", () -> {
            attendu(dossier("D-1", Garantie.VOL, MARDI), dossier("D-1", Garantie.TIERS, JEUDI));
            differents(dossier("D-1", Garantie.VOL, MARDI), dossier("D-2", Garantie.VOL, MARDI));
        });
        verifier("VO", "un montant négatif est refusé", () -> refuse(() -> new Montant(-1)));

        titre("Règles A1 à A18");
        verifier("A1", "un contrat lu contient la garantie tiers et un véhicule", () -> {
            refuse(() -> contrat(Set.of(Garantie.VOL)));
            refuse(() -> new Vehicule(" "));
        });
        verifier("A2", "une déclaration de vol en retard est acceptée, le retard est noté", () -> {
            DossierSinistre dossier = dossierDeclare("D-A2", Garantie.VOL,
                    LocalDate.of(2025, 3, 8), LocalDate.of(2025, 3, 12), null);
            attendu(true, dossier.declaration().retard().estConstate());
            attendu(EtatDossier.DECLARE, dossier.etat());
        });
        verifier("A2", "seul le gestionnaire du dossier décide d'un refus", () -> {
            DossierSinistre dossier = dossierDeclare("D-A2B", Garantie.VOL, MARDI, MARDI, null);
            refuse(() -> dossier.refuser(new GestionnaireId("G-AUTRE")));
            dossier.refuser(REY);
            attendu(EtatDossier.REFUSE, dossier.etat());
        });
        verifier("A3", "un sinistre n'est pas couvert si la garantie n'est pas souscrite", () -> {
            DossierSinistre dossier = dossierDeclare("D-A3", Garantie.VOL, MARDI, MARDI, null);
            refuse(() -> dossier.verifierCouverture(contrat(Set.of(Garantie.TIERS))));
        });
        verifier("A4", "la responsabilité n'accepte que 0 %, 50 % ou 100 %", () -> {
            refuse(() -> new Responsabilite(25));
            attendu(50, new Responsabilite(50).pourcentage());
        });
        verifier("A4", "avec un constat, le gestionnaire ne fixe pas lui-même la responsabilité", () -> {
            DossierSinistre dossier = dossierDeclare("D-A4", Garantie.TOUS_RISQUES, MARDI, MARDI,
                    new ConstatAmiable(new Responsabilite(50), TIERS));
            refuse(() -> dossier.fixerResponsabilite(new Responsabilite(100), JEUDI));
            dossier.fixerResponsabilite(JEUDI);
            attendu(50, dossier.responsabilite().pourcentage());
        });
        verifier("A5", "le barème donne 300 €, 500 €, 0 € et 100 €", () -> {
            BaremeFranchises b = BAREMES.get(1);
            attendu(300, b.franchisePour(fr.td.baremes.Garantie.TOUS_RISQUES, Agrement.NON_AGREE).enMontant().euros());
            attendu(500, b.franchisePour(fr.td.baremes.Garantie.VOL, Agrement.NON_AGREE).enMontant().euros());
            attendu(0, b.franchisePour(fr.td.baremes.Garantie.BRIS_DE_GLACE, Agrement.AGREE).enMontant().euros());
            attendu(100, b.franchisePour(fr.td.baremes.Garantie.BRIS_DE_GLACE, Agrement.NON_AGREE).enMontant().euros());
        });
        verifier("A6", "pas de franchise si non responsable et tiers identifié", () -> {
            attendu(Franchise.AUCUNE, new CalculIndemnite().franchise(
                    sinistre(Garantie.TOUS_RISQUES, MARDI), null, new Responsabilite(0), TIERS, BAREMES));
        });
        verifier("A7", "au-delà de 1 500 € estimés, aucun montant sans rapport d'expertise", () -> {
            DossierSinistre dossier = dossierInstruit("D-A7", Garantie.TOUS_RISQUES, new Responsabilite(100));
            dossier.estimerDommages(new DommagesEstimes(new Montant(1501)));
            dossier.enregistrerFacture(new Facture(new Montant(1501), AUTRE, JEUDI));
            refuse(() -> dossier.proposerIndemnite(BAREMES, JEUDI));
            dossier.estimerDommages(new DommagesEstimes(new Montant(1500)));
            attendu(false, dossier.expertiseObligatoire());
        });
        verifier("A8", "véhicule irréparable : valeur expert moins franchise", () -> {
            attendu(new Montant(2900), dossierExpertise("D-A8").proposerIndemnite(BAREMES, JEUDI));
        });
        verifier("A8", "la valeur déclarée ne sert jamais de plafond", () -> {
            DossierSinistre dossier = dossierExpertise("D-A8B");
            dossier.proposerIndemnite(BAREMES, JEUDI);
            differents(new Montant(5000 - 300), dossier.proposition().indemnite());
        });
        verifier("A9", "garantie tiers : rien à 100 %, la moitié à 50 %", () -> {
            attendu(Montant.ZERO, baseTiers(100));
            attendu(new Montant(450), baseTiers(50));
        });
        verifier("A10", "pas de versement sans accord, ni plus de 30 jours après", () -> {
            DossierSinistre sansAccord = dossierExpertise("D-A10");
            sansAccord.proposerIndemnite(BAREMES, JEUDI);
            refuse(() -> sansAccord.verser(ASSURE, JEUDI));
            sansAccord.accepterMontant(JEUDI);
            refuse(() -> sansAccord.verser(ASSURE, JEUDI.plusDays(31)));
            sansAccord.verser(ASSURE, JEUDI.plusDays(30));
            attendu(EtatDossier.VERSE, sansAccord.etat());
        });
        verifier("A11", "l'assuré peut contester le montant une seule fois", () -> {
            DossierSinistre dossier = dossierExpertise("D-A11");
            dossier.proposerIndemnite(BAREMES, JEUDI);
            dossier.contesterMontant(JEUDI, Demande.NON_DEMANDEE);
            refuse(() -> dossier.contesterMontant(JEUDI, Demande.NON_DEMANDEE));
        });
        verifier("A12", "moins de 15 jours après la souscription : indemnisation suspendue", () -> {
            DossierSinistre dossier = dossierInstruit("D-A12", Garantie.TOUS_RISQUES, new Responsabilite(100));
            dossier.enregistrerFacture(new Facture(new Montant(1000), AUTRE, JEUDI));
            dossier.evaluerSuspicionFraude(contratSouscritLe(MARDI.minusDays(14)), historique(), JEUDI);
            attendu(EtatDossier.INDEMNISATION_SUSPENDUE, dossier.etat());
            refuse(() -> dossier.proposerIndemnite(BAREMES, JEUDI));
        });
        verifier("A12", "15 jours pile après la souscription : pas de suspicion", () -> {
            DossierSinistre dossier = dossierInstruit("D-A12B", Garantie.TOUS_RISQUES, new Responsabilite(100));
            dossier.evaluerSuspicionFraude(contratSouscritLe(MARDI.minusDays(15)), historique(), JEUDI);
            attendu(null, dossier.suspicion());
        });
        verifier("A12", "3e sinistre en 12 mois : indemnisation suspendue", () -> {
            DossierSinistre dossier = dossierInstruit("D-A12C", Garantie.TOUS_RISQUES, new Responsabilite(100));
            dossier.evaluerSuspicionFraude(contratAncien(),
                    historique(ligne(MARDI.minusMonths(2), false), ligne(MARDI.minusMonths(11), false)), JEUDI);
            attendu(MotifSuspicion.TROISIEME_SINISTRE, dossier.suspicion().motif());
        });
        verifier("A13", "le coefficient de bonus-malus garde ses bornes (calcul orphelin)", () -> {
            refuse(() -> new CoefficientBonusMalus(3.51));
            refuse(() -> new CoefficientBonusMalus(0.49));
        });
        verifier("A15", "un gestionnaire a au plus 60 dossiers ouverts", () -> {
            Gestionnaire gestionnaire = gestionnaireAvec60DossiersOuverts();
            refuse(() -> gestionnaire.ouvrir(new DossierSinistreId("D-61")));
            gestionnaire.cloturer(new DossierSinistreId("D-1"));
            gestionnaire.ouvrir(new DossierSinistreId("D-61"));
        });
        verifier("A16", "chez un réparateur agréé, le versement va au garage", () -> {
            attendu(AGREE.nom(), Versement.pour(new Montant(1), ASSURE, AGREE, JEUDI).destinataire().nom());
            attendu(ASSURE.nom(), Versement.pour(new Montant(1), ASSURE, AUTRE, JEUDI).destinataire().nom());
        });
        verifier("A17", "un sinistre pendant la suspension du contrat n'est pas couvert", () -> {
            ContratLu suspendu = contrat(Set.of(Garantie.TIERS, Garantie.TOUS_RISQUES),
                    LocalDate.of(2020, 1, 1), List.of(new Periode(MARDI.minusDays(1), MARDI.plusDays(1))));
            DossierSinistre dossier = dossierDeclare("D-A17", Garantie.TOUS_RISQUES, MARDI, MARDI, null);
            refuse(() -> dossier.verifierCouverture(suspendu));
        });
        verifier("A18", "un dossier classé sans suite ne déclenche pas A12", () -> {
            DossierSinistre dossier = dossierInstruit("D-A18", Garantie.TOUS_RISQUES, new Responsabilite(100));
            dossier.classerSansSuite();
            dossier.evaluerSuspicionFraude(contratSouscritLe(MARDI.minusDays(2)), historique(), JEUDI);
            attendu(EtatDossier.CLASSE_SANS_SUITE, dossier.etat());
        });
        verifier("A18", "un dossier classé sans suite n'entre pas dans le compte de A12", () -> {
            attendu(0, historique(ligne(MARDI.minusMonths(1), true))
                    .compterSur12Mois(MARDI));
        });

        titre("Hypothèses H1 à H22");
        verifier("H1", "bris de glace et sinistres non responsables comptent, sur 12 mois", () -> {
            HistoriqueSinistres h = historique(ligne(MARDI.minusMonths(1), false),
                    ligne(MARDI.minusMonths(13), false));
            attendu(1, h.compterSur12Mois(MARDI));
        });
        verifier("H2", "le silence ne vaut pas accord, A10 ne démarre pas", () -> {
            DossierSinistre dossier = dossierExpertise("D-H2");
            dossier.proposerIndemnite(BAREMES, JEUDI);
            refuse(() -> dossier.verser(ASSURE, JEUDI.plusDays(365)));
            attendu(null, dossier.accord());
            attendu(EtatDossier.MONTANT_PROPOSE, dossier.etat());
        });
        verifier("H3", "un conducteur non déclaré est noté, le sinistre reste couvert", () -> {
            Sinistre sinistre = sinistre(Garantie.TOUS_RISQUES, MARDI);
            Conducteur fils = new Conducteur(new fr.td.declaration.Nom("Fils"), Role.NON_DECLARE);
            DossierSinistre dossier = new DossierSinistre(new DossierSinistreId("D-H3"), sinistre, REY);
            dossier.enregistrerDeclaration(Declaration.de(sinistre, MARDI, Canal.EN_LIGNE, new Photos(List.of()), null, fils));
            dossier.noterConducteur(contratAncien());
            dossier.verifierCouverture(contratAncien());
            attendu(true, dossier.conducteurNonDeclare());
            attendu(EtatDossier.EN_INSTRUCTION, dossier.etat());
        });
        verifier("H4", "le dossier garde la date où la responsabilité est fixée", () -> {
            DossierSinistre dossier = dossierDeclare("D-H4", Garantie.TOUS_RISQUES, MARDI, MARDI, null);
            dossier.fixerResponsabilite(new Responsabilite(100), MARDI.plusWeeks(3));
            attendu(MARDI.plusWeeks(3), dossier.dateResponsabilite());
        });
        verifier("H5", "le vol retrouvé abîmé reste dans le dossier, une seule franchise", () -> {
            DossierSinistre dossier = dossierInstruit("D-H5", Garantie.VOL, null);
            dossier.estimerDommages(new DommagesEstimes(new Montant(1000)));
            dossier.estimerDommages(new DommagesEstimes(new Montant(2000)));
            attendu(true, dossier.expertiseObligatoire());
            attendu(500, dossier.franchiseApplicable(BAREMES).enMontant().euros());
        });
        verifier("H6", "vol du week-end : 2 jours ouvrés courent lundi et mardi", () -> {
            LocalDate samedi = LocalDate.of(2025, 3, 8);
            attendu(new JoursOuvres(2), JoursOuvres.entre(samedi, LocalDate.of(2025, 3, 11)));
            attendu(new JoursOuvres(3), JoursOuvres.entre(samedi, LocalDate.of(2025, 3, 12)));
        });
        verifier("H7", "sans expertise, l'indemnité repose sur la facture", () -> {
            DossierSinistre dossier = dossierInstruit("D-H7", Garantie.BRIS_DE_GLACE, null);
            refuse(() -> dossier.proposerIndemnite(BAREMES, JEUDI));
            dossier.enregistrerFacture(new Facture(new Montant(620), AUTRE, JEUDI));
            attendu(new Montant(520), dossier.proposerIndemnite(BAREMES, JEUDI));
        });
        verifier("H8", "réparateur agréé à franchise nulle : le choix vaut accord", () -> {
            DossierSinistre dossier = dossierInstruit("D-H8", Garantie.BRIS_DE_GLACE, null);
            dossier.enregistrerFacture(new Facture(new Montant(620), AGREE, JEUDI));
            attendu(new Montant(620), dossier.proposerIndemnite(BAREMES, JEUDI));
            attendu(OrigineAccord.CHOIX_REPARATEUR_AGREE, dossier.accord().origine());
            attendu(JEUDI, dossier.accord().date());
        });
        verifier("H8", "franchise au-dessus de 0 € : il faut accepter le montant", () -> {
            DossierSinistre dossier = dossierInstruit("D-H8B", Garantie.BRIS_DE_GLACE, null);
            dossier.enregistrerFacture(new Facture(new Montant(620), AUTRE, JEUDI));
            dossier.proposerIndemnite(BAREMES, JEUDI);
            attendu(null, dossier.accord());
        });
        verifier("H9", "la contre-expertise remplace la valeur expert, sans 2e contestation", () -> {
            DossierSinistre dossier = dossierExpertise("D-H9");
            dossier.proposerIndemnite(BAREMES, JEUDI);
            dossier.contesterMontant(JEUDI, Demande.DEMANDEE);
            refuse(() -> dossier.proposerIndemnite(BAREMES, JEUDI));
            dossier.enregistrerContreExpertise(rapport(3500, 4800, CodeVei.VEI));
            attendu(new Montant(3200), dossier.proposerIndemnite(BAREMES, JEUDI.plusDays(10)));
            refuse(() -> dossier.contesterMontant(JEUDI, Demande.NON_DEMANDEE));
        });
        verifier("H10", "la suspension ne change pas le gestionnaire", () -> {
            DossierSinistre dossier = dossierInstruit("D-H10", Garantie.TOUS_RISQUES, new Responsabilite(100));
            dossier.evaluerSuspicionFraude(contratSouscritLe(MARDI.minusDays(2)), historique(), JEUDI);
            attendu(REY, dossier.gestionnaire());
            dossier.leverSuspension();
            attendu(EtatDossier.EN_INSTRUCTION, dossier.etat());
            attendu(REY, dossier.gestionnaire());
        });
        verifier("H10", "une suspension confirmée ne se lève plus", () -> {
            DossierSinistre dossier = dossierInstruit("D-H10B", Garantie.TOUS_RISQUES, new Responsabilite(100));
            dossier.evaluerSuspicionFraude(contratSouscritLe(MARDI.minusDays(2)), historique(), JEUDI);
            dossier.confirmerSuspension();
            refuse(dossier::leverSuspension);
        });
        verifier("H11", "les 15 jours de A12 sont calendaires", () -> {
            attendu(12, JoursCalendaires.entre(LocalDate.of(2025, 3, 2), LocalDate.of(2025, 3, 14)).nombre());
        });
        verifier("H12", "bris de glace et vol : 0 % sans geste, franchise toujours due", () -> {
            DossierSinistre dossier = dossierInstruit("D-H12", Garantie.VOL, null);
            attendu(0, dossier.responsabilite().pourcentage());
            attendu(500, dossier.franchiseApplicable(BAREMES).enMontant().euros());
        });
        verifier("H13", "à 50 %, la franchise s'applique entière", () -> {
            attendu(300, new CalculIndemnite().franchise(
                    sinistre(Garantie.TOUS_RISQUES, MARDI), null, new Responsabilite(50), TIERS, BAREMES).enMontant().euros());
        });
        verifier("H14", "le barème applicable est celui de la date du sinistre", () -> {
            List<BaremeFranchises> baremes = List.of(bareme(2024, 250), bareme(2025, 300));
            DossierSinistre dossier = dossierInstruit("D-H14", Garantie.TOUS_RISQUES, new Responsabilite(100));
            attendu(300, dossier.franchiseApplicable(baremes).enMontant().euros());
            attendu(250, BaremeFranchises.enVigueurLe(LocalDate.of(2024, 6, 1), baremes)
                    .franchisePour(fr.td.baremes.Garantie.TOUS_RISQUES, Agrement.NON_AGREE)
                    .enMontant().euros());
        });
        verifier("H22", "garantie tiers seule : pas de franchise, la moitié des dommages à 50 %", () -> {
            DossierSinistre dossier = dossierInstruit("D-H22", Garantie.TIERS, new Responsabilite(50));
            dossier.enregistrerFacture(new Facture(new Montant(900), AUTRE, JEUDI));
            attendu(Franchise.AUCUNE, dossier.franchiseApplicable(BAREMES));
            attendu(new Montant(450), dossier.proposerIndemnite(BAREMES, JEUDI));
        });

        verifier("H15", "un code inconnu de PaySûr ou d'Expertis est refusé, jamais deviné", () -> {
            refuse(() -> new TraducteurPaySur().resultat("PENDING_REVIEW"));
            refuse(() -> new TraducteurExpertis().rapport(3200, 4800, "XYZ"));
        });

        titre("ACL : ContratPlus, PaySûr et Expertis");
        verifier("ACL", "les codes et les centimes de PaySûr deviennent des mots du modèle", () -> {
            TraducteurPaySur paySur = new TraducteurPaySur();
            attendu(ResultatVersement.CONFIRME, paySur.resultat("SENT"));
            attendu(ResultatVersement.REJETE, paySur.resultat("REJECTED_IBAN"));
            attendu(620, paySur.montant(62000).euros());
            refuse(() -> paySur.montant(62050));
        });
        verifier("ACL", "les champs d'Expertis deviennent un RapportExpertise", () -> {
            RapportExpertise rapport = new TraducteurExpertis().rapport(3200, 4800, "VEI");
            attendu(CodeVei.VEI, rapport.irreparable());
            attendu(true, rapport.estIrreparable());
        });
        verifier("ACL", "un virement rejeté par PaySûr est à refaire", () -> {
            DossierSinistre dossier = dossierExpertise("D-IBAN");
            dossier.proposerIndemnite(BAREMES, JEUDI);
            dossier.accepterMontant(JEUDI);
            fr.td.versement.Versement virement = fr.td.versement.Versement.depuis(dossier.verser(ASSURE, JEUDI))
                    .avecResultat(new TraducteurPaySur().resultat("REJECTED_IBAN"));
            new SuiviDuVirement().quand(virement, dossier);
            attendu(EtatDossier.ACCORD_DONNE, dossier.etat());
            dossier.verser(ASSURE, JEUDI.plusDays(1));
            attendu(EtatDossier.VERSE, dossier.etat());
        });

        verifier("ACL", "une police ContratPlus devient un ContratLu", () -> {
            ContratLu contrat = new TraducteurContratPlus().contrat(policeContratPlus("TOUS RISQUES"));
            attendu(Set.of(Garantie.TIERS, Garantie.TOUS_RISQUES), contrat.garanties());
            attendu(new Vehicule("Clio 2011"), contrat.vehicule());
            attendu(false, contrat.actifLe(LocalDate.of(2025, 2, 10)));
            attendu(true, contrat.actifLe(MARDI));
        });
        verifier("ACL", "une suspension de la police ContratPlus rend le contrat inactif (A17)", () -> {
            PoliceContratPlus suspendue = new PoliceContratPlus("POL-0043", "Clio 2011", "Assuré de test",
                    "Assuré de test", List.of("TIERS"), LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                    List.<LocalDate[]>of(new LocalDate[] {MARDI.minusDays(1), MARDI.plusDays(1)}),
                    List.of("Conducteur principal"), 5000, 1.0);
            ContratLu contrat = new TraducteurContratPlus().contrat(suspendue);
            attendu(false, contrat.actifLe(MARDI));
            attendu(true, contrat.actifLe(JEUDI));
        });
        verifier("H16", "un libellé de garantie inconnu de ContratPlus est refusé", () -> {
            refuse(() -> new TraducteurContratPlus().contrat(policeContratPlus("ASSISTANCE")));
        });

        titre("Événements du core et un mot, deux modèles");
        verifier("EV1", "CouvertureVerifiee est produite, rien ne change si A3 refuse", () -> {
            DossierSinistre couvert = dossierDeclare("D-EV1", Garantie.VOL, MARDI, MARDI, null);
            attendu(new CouvertureVerifiee(couvert.id()), couvert.verifierCouverture(contratAncien()));
            DossierSinistre refuse = dossierDeclare("D-EV1B", Garantie.VOL, MARDI, MARDI, null);
            refuse(() -> refuse.verifierCouverture(contrat(Set.of(Garantie.TIERS))));
            attendu(EtatDossier.DECLARE, refuse.etat());
        });
        verifier("EV2", "IndemniteVersee est produite, rien ne change si A10 refuse", () -> {
            DossierSinistre dossier = dossierExpertise("D-EV2");
            dossier.proposerIndemnite(BAREMES, JEUDI);
            dossier.accepterMontant(JEUDI);
            refuse(() -> dossier.verser(ASSURE, JEUDI.plusDays(31)));
            attendu(EtatDossier.ACCORD_DONNE, dossier.etat());
            attendu(null, dossier.versement());
            attendu(new IndemniteVersee(dossier.id(), new Montant(2900), new Destinataire(ASSURE.nom()), JEUDI),
                    dossier.verser(ASSURE, JEUDI));
        });
        verifier("2 modèles", "Versement : deux classes, un même DossierSinistreId", () -> {
            DossierSinistre dossier = dossierExpertise("D-2M");
            dossier.proposerIndemnite(BAREMES, JEUDI);
            dossier.accepterMontant(JEUDI);
            fr.td.versement.Versement virement = fr.td.versement.Versement.depuis(dossier.verser(ASSURE, JEUDI));
            attendu(dossier.id(), virement.dossier());
            attendu(dossier.versement().indemnite().euros(), virement.indemnite().euros());
            attendu(ResultatVersement.EN_ATTENTE, virement.resultat());
        });

        titre("Hotspots tranchés au J2");
        verifier("H8", "réparateur agréé mais franchise de 300 € : il faut accepter le montant", () -> {
            DossierSinistre dossier = dossierInstruit("D-H8C", Garantie.TOUS_RISQUES, new Responsabilite(100));
            dossier.enregistrerFacture(new Facture(new Montant(900), AGREE, JEUDI));
            attendu(new Montant(600), dossier.proposerIndemnite(BAREMES, JEUDI));
            attendu(null, dossier.accord());
        });
        verifier("H18", "une suspension confirmée laisse le gestionnaire refuser le dossier", () -> {
            DossierSinistre dossier = dossierInstruit("D-H18", Garantie.TOUS_RISQUES, new Responsabilite(100));
            dossier.evaluerSuspicionFraude(contratSouscritLe(MARDI.minusDays(2)), historique(), JEUDI);
            dossier.confirmerSuspension();
            dossier.refuser(REY);
            attendu(EtatDossier.REFUSE, dossier.etat());
        });
        verifier("H19", "un virement rejeté se refait, mais les 30 jours partent toujours de l'accord", () -> {
            DossierSinistre dossier = dossierExpertise("D-H19");
            dossier.proposerIndemnite(BAREMES, JEUDI);
            dossier.accepterMontant(JEUDI);
            dossier.verser(ASSURE, JEUDI.plusDays(20));
            dossier.enregistrerVirementRejete();
            refuse(() -> dossier.verser(ASSURE, JEUDI.plusDays(31)));
        });
        verifier("H20", "un dossier versé ne se clôture qu'après la confirmation de PaySûr", () -> {
            DossierSinistre dossier = dossierExpertise("D-H20");
            dossier.proposerIndemnite(BAREMES, JEUDI);
            dossier.accepterMontant(JEUDI);
            fr.td.versement.Versement virement = fr.td.versement.Versement.depuis(dossier.verser(ASSURE, JEUDI));
            refuse(dossier::cloturer);
            new SuiviDuVirement().quand(virement.avecResultat(new TraducteurPaySur().resultat("SENT")), dossier);
            dossier.cloturer();
            attendu(EtatDossier.CLOTURE, dossier.etat());
        });

        titre("Domain service : CalculIndemnite");
        verifier("DS", "le calcul croise rapport, facture, garantie et barème", () -> {
            CalculIndemnite calcul = new CalculIndemnite();
            Responsabilite totale = new Responsabilite(100);
            Montant base = calcul.base(Garantie.TOUS_RISQUES, totale, rapport(3200, 4800, CodeVei.VEI), null);
            Franchise franchise = calcul.franchise(sinistre(Garantie.TOUS_RISQUES, MARDI), null, totale, null, BAREMES);
            attendu(new Montant(2900), calcul.indemnite(base, franchise));
            refuse(() -> calcul.base(Garantie.TOUS_RISQUES, totale, null, null));
        });

        titre("Scénarios SC1 à SC3");
        verifier("SC1", "Mme Roux : pare-brise chez un réparateur agréé, 620 € versés au garage", () -> {
            DossierSinistre dossier = dossierInstruit("D-ROUX", Garantie.BRIS_DE_GLACE, null);
            dossier.enregistrerFacture(new Facture(new Montant(620), AGREE, JEUDI));
            attendu(new Montant(620), dossier.proposerIndemnite(BAREMES, JEUDI));
            attendu(OrigineAccord.CHOIX_REPARATEUR_AGREE, dossier.accord().origine());
            dossier.verser(ASSURE, JEUDI);
            attendu(AGREE.nom(), dossier.versement().destinataire().nom());
            attendu(EtatDossier.VERSE, dossier.etat());
        });
        verifier("SC2", "M. Lambert : 2 900 € proposés, contestés une fois, pas deux", () -> {
            DossierSinistre dossier = dossierExpertise("D-LAMBERT");
            attendu(new Montant(2900), dossier.proposerIndemnite(BAREMES, JEUDI));
            dossier.contesterMontant(JEUDI, Demande.DEMANDEE);
            refuse(() -> dossier.contesterMontant(JEUDI, Demande.DEMANDEE));
            refuse(() -> dossier.verser(ASSURE, JEUDI));
            attendu(EtatDossier.MONTANT_CONTESTE, dossier.etat());
        });
        verifier("SC3", "M. Caron : couverture vérifiée, la policy suspend l'indemnisation", () -> {
            LocalDate le2 = LocalDate.of(2025, 3, 2);
            LocalDate le14 = LocalDate.of(2025, 3, 14);
            ContratLu contrat = contratSouscritLe(le2);
            DossierSinistre dossier = dossierDeclare("D-CARON", Garantie.TOUS_RISQUES, le14, le14,
                    new ConstatAmiable(new Responsabilite(0), TIERS));
            dossier.fixerResponsabilite(le14);
            CouvertureVerifiee verifiee = dossier.verifierCouverture(contrat);
            Optional<SuspicionFraude> suspicion = new EvaluationFraudeApresCouverture()
                    .quand(verifiee, dossier, contrat, historique(), le14);
            attendu(MotifSuspicion.SOUSCRIPTION_RECENTE, suspicion.orElseThrow().motif());
            attendu(EtatDossier.INDEMNISATION_SUSPENDUE, dossier.etat());
            refuse(() -> dossier.proposerIndemnite(BAREMES, le14));
            attendu(REY, dossier.gestionnaire());
        });

        bilan();
    }

    // ---------------------------------------------------------------------
    // Utilitaires : les réponses des systèmes externes sont de simples valeurs
    // ---------------------------------------------------------------------

    /** Une ligne bris de glace par garage, sans ligne tiers (Q9). */
    static BaremeFranchises bareme(int annee, int tousRisques) {
        Franchise vol = franchise(500);
        Franchise risques = franchise(tousRisques);
        return new BaremeFranchises(
                new fr.td.baremes.Periode(LocalDate.of(annee, 1, 1), LocalDate.of(annee, 12, 31)),
                Map.of(Agrement.AGREE, Map.of(fr.td.baremes.Garantie.TOUS_RISQUES, risques,
                                fr.td.baremes.Garantie.VOL, vol, fr.td.baremes.Garantie.BRIS_DE_GLACE, Franchise.AUCUNE),
                        Agrement.NON_AGREE, Map.of(fr.td.baremes.Garantie.TOUS_RISQUES, risques,
                                fr.td.baremes.Garantie.VOL, vol, fr.td.baremes.Garantie.BRIS_DE_GLACE, franchise(100))));
    }

    static Franchise franchise(int euros) {
        return new Franchise(new fr.td.baremes.Montant(euros));
    }

    static Sinistre sinistre(Garantie garantie, LocalDate date) {
        return new Sinistre(date, new Lieu("Saumur"), new Circonstances("Récit de test"),
                fr.td.declaration.Garantie.valueOf(garantie.name()));
    }

    static DossierSinistre dossier(String id, Garantie garantie, LocalDate date) {
        return new DossierSinistre(new DossierSinistreId(id), sinistre(garantie, date), REY);
    }

    static DossierSinistre dossierDeclare(String id, Garantie garantie, LocalDate date,
                                          LocalDate dateDeclaration, ConstatAmiable constat) {
        DossierSinistre dossier = dossier(id, garantie, date);
        dossier.enregistrerDeclaration(Declaration.de(sinistre(garantie, date), dateDeclaration,
                Canal.EN_LIGNE, new Photos(List.of()), constat, CONDUCTEUR));
        return dossier;
    }

    /** Dossier couvert. Avec une responsabilité nulle, H12 s'applique selon la garantie. */
    static DossierSinistre dossierInstruit(String id, Garantie garantie, Responsabilite responsabilite) {
        DossierSinistre dossier = dossierDeclare(id, garantie, MARDI, MARDI, null);
        dossier.verifierCouverture(contratAncien());
        if (responsabilite != null) {
            dossier.fixerResponsabilite(responsabilite, MARDI);
        }
        return dossier;
    }

    /** La Clio de M. Lambert : Expertis simulé. */
    static DossierSinistre dossierExpertise(String id) {
        DossierSinistre dossier = dossierInstruit(id, Garantie.TOUS_RISQUES, new Responsabilite(100));
        dossier.estimerDommages(new DommagesEstimes(new Montant(4800)));
        dossier.missionnerExpert();
        dossier.enregistrerExpertise(rapport(3200, 4800, CodeVei.VEI));
        return dossier;
    }

    static Montant baseTiers(int pourcentage) {
        DossierSinistre dossier = dossierInstruit("D-A9-" + pourcentage, Garantie.TIERS,
                new Responsabilite(pourcentage));
        dossier.enregistrerFacture(new Facture(new Montant(900), AUTRE, JEUDI));
        return dossier.baseIndemnite();
    }

    static RapportExpertise rapport(int valeur, int cout, CodeVei code) {
        return new RapportExpertise(new ValeurExpert(new fr.td.expertise.Montant(valeur)),
                new CoutReparation(new fr.td.expertise.Montant(cout)), code);
    }

    static ContratLu contratAncien() {
        return contratSouscritLe(LocalDate.of(2020, 1, 1));
    }

    static ContratLu contratSouscritLe(LocalDate souscription) {
        return contrat(Set.of(Garantie.values()), souscription, List.of());
    }

    static ContratLu contrat(Set<Garantie> garanties) {
        return contrat(garanties, LocalDate.of(2020, 1, 1), List.of());
    }

    static ContratLu contrat(Set<Garantie> garanties, LocalDate souscription, List<Periode> suspensions) {
        return new ContratLu(new Vehicule("Véhicule de test"),
                new Souscripteur(ASSURE.nom()), ASSURE, garanties,
                new PeriodeCouverture(souscription, LocalDate.of(2030, 12, 31), suspensions),
                souscription, Set.of(CONDUCTEUR),
                new ValeurDeclaree(new Montant(5000)), new CoefficientBonusMalus(1.0));
    }

    /** ContratPlus simulé : ce qu'il envoie, avec ses mots (H16). */
    static PoliceContratPlus policeContratPlus(String garantie) {
        return new PoliceContratPlus("POL-0042", "Clio 2011", "Assuré de test", "Assuré de test",
                List.of("TIERS", garantie), LocalDate.of(2025, 3, 1), LocalDate.of(2026, 2, 28),
                List.of(), List.of("Conducteur principal"), 5000, 1.0);
    }

    static HistoriqueSinistres historique(HistoriqueSinistres.Ligne... lignes) {
        return new HistoriqueSinistres(List.of(lignes));
    }

    static HistoriqueSinistres.Ligne ligne(LocalDate date, boolean classeSansSuite) {
        return new HistoriqueSinistres.Ligne(date, classeSansSuite);
    }

    static Gestionnaire gestionnaireAvec60DossiersOuverts() {
        Gestionnaire gestionnaire = new Gestionnaire(REY);
        for (int i = 1; i <= Gestionnaire.MAX_DOSSIERS_OUVERTS; i++) {
            gestionnaire.ouvrir(new DossierSinistreId("D-" + i));
        }
        return gestionnaire;
    }
}
