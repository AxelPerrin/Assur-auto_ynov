package fr.td.domaine;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Suivi d'un seul sinistre, de l'ouverture à la clôture.
 * Le gestionnaire est final : il ne change jamais (A15, H10).
 */
public class DossierSinistre {

    private static final CalculIndemnite CALCUL = new CalculIndemnite();

    private final DossierSinistreId id;
    private final Sinistre sinistre;
    private final GestionnaireId gestionnaire;
    private EtatDossier etat = EtatDossier.DECLARE;
    private Declaration declaration;
    private boolean conducteurNonDeclare;
    private Responsabilite responsabilite;
    private LocalDate dateResponsabilite;
    private DommagesEstimes dommages;
    private RapportExpertise rapport;
    private Facture facture;
    private MontantPropose proposition;
    private Accord accord;
    private SuspicionFraude suspicion;
    private EtatDossier etatAvantSuspension;
    private boolean suspensionConfirmee;
    private Versement versement;

    public DossierSinistre(DossierSinistreId id, Sinistre sinistre, GestionnaireId gestionnaire) {
        this.id = Objects.requireNonNull(id);
        this.sinistre = Objects.requireNonNull(sinistre);
        this.gestionnaire = Objects.requireNonNull(gestionnaire);
    }

    public DossierSinistreId id() {
        return id;
    }

    public GestionnaireId gestionnaire() {
        return gestionnaire;
    }

    public EtatDossier etat() {
        return etat;
    }

    public Declaration declaration() {
        return declaration;
    }

    public boolean conducteurNonDeclare() {
        return conducteurNonDeclare;
    }

    public Responsabilite responsabilite() {
        return responsabilite;
    }

    public LocalDate dateResponsabilite() {
        return dateResponsabilite;
    }

    public MontantPropose proposition() {
        return proposition;
    }

    public Accord accord() {
        return accord;
    }

    public SuspicionFraude suspicion() {
        return suspicion;
    }

    public Versement versement() {
        return versement;
    }

    /** A2 : le retard est noté par Declaration. H12 : ni constat ni geste en vol et bris de glace. */
    public void enregistrerDeclaration(Declaration declaration) {
        exigerEtat(EtatDossier.DECLARE);
        this.declaration = Objects.requireNonNull(declaration);
        boolean sansTiers = sinistre.garantie() == Garantie.VOL
                || sinistre.garantie() == Garantie.BRIS_DE_GLACE;
        if (sansTiers && declaration.constat() == null) {
            retenirResponsabilite(new Responsabilite(0), declaration.date());
        }
    }

    /** H3 : noté pour le gestionnaire, sans effet sur la couverture. */
    public void noterConducteur(ContratLu contrat) {
        exigerDeclaration();
        this.conducteurNonDeclare = !contrat.aDeclare(declaration.conducteur());
    }

    /** A3, A17. */
    public CouvertureVerifiee verifierCouverture(ContratLu contrat) {
        exigerDeclaration();
        exigerEtat(EtatDossier.DECLARE);
        if (!contrat.couvre(sinistre)) {
            throw new CouvertureRefusee(
                    "un sinistre n'est couvert que si le contrat était actif et la garantie souscrite");
        }
        this.etat = EtatDossier.EN_INSTRUCTION;
        return new CouvertureVerifiee(id);
    }

    /** A4 : d'après le constat amiable. */
    public void fixerResponsabilite(LocalDate date) {
        exigerDeclaration();
        if (declaration.constat() == null) {
            throw new IllegalStateException("sans constat, le gestionnaire fixe la responsabilité");
        }
        retenirResponsabilite(declaration.constat().responsabilite(), date);
    }

    /** A4 : par le gestionnaire, seulement s'il n'y a pas de constat. */
    public void fixerResponsabilite(Responsabilite responsabilite, LocalDate date) {
        exigerDeclaration();
        if (declaration.constat() != null) {
            throw new IllegalStateException("avec un constat, la responsabilité vient du constat");
        }
        retenirResponsabilite(responsabilite, date);
    }

    /** A7. H5 : une nouvelle estimation remplace la précédente. */
    public void estimerDommages(DommagesEstimes dommages) {
        exigerDossierEnCours();
        this.dommages = Objects.requireNonNull(dommages);
    }

    public boolean expertiseObligatoire() {
        return dommages != null && dommages.exigeExpertise();
    }

    public void missionnerExpert() {
        exigerEtat(EtatDossier.EN_INSTRUCTION);
        this.etat = EtatDossier.EN_EXPERTISE;
    }

    public void enregistrerExpertise(RapportExpertise rapport) {
        exigerEtat(EtatDossier.EN_EXPERTISE);
        this.rapport = Objects.requireNonNull(rapport);
        this.etat = EtatDossier.EN_INSTRUCTION;
    }

    /** H9 : la contre-expertise remplace le rapport, un nouveau montant reste à proposer. */
    public void enregistrerContreExpertise(RapportExpertise rapport) {
        exigerEtat(EtatDossier.MONTANT_CONTESTE);
        if (!contreExpertiseDemandee()) {
            throw new IllegalStateException("aucune contre-expertise demandée");
        }
        this.rapport = Objects.requireNonNull(rapport);
        this.etat = EtatDossier.EN_INSTRUCTION;
    }

    public void enregistrerFacture(Facture facture) {
        exigerDossierEnCours();
        this.facture = Objects.requireNonNull(facture);
    }

    /**
     * A12, A18. Les 15 jours sont calendaires, de la souscription à la date du sinistre (H11).
     * L'historique compte les sinistres passés : avec 2, celui-ci est le 3e (H1).
     */
    public void evaluerSuspicionFraude(ContratLu contrat, HistoriqueSinistres historique, LocalDate date) {
        if (etat == EtatDossier.CLASSE_SANS_SUITE) {
            return;
        }
        exigerDossierEnCours();
        if (JoursCalendaires.entre(contrat.souscription(), sinistre.date()).nombre() < 15) {
            suspendre(MotifSuspicion.SOUSCRIPTION_RECENTE, date);
        } else if (historique.compterSur12Mois(sinistre.date()) >= 2) {
            suspendre(MotifSuspicion.TROISIEME_SINISTRE, date);
        }
    }

    /** H10 : l'équipe vol et fraude lève la suspension, le gestionnaire reste le même. */
    public void leverSuspension() {
        exigerEtat(EtatDossier.INDEMNISATION_SUSPENDUE);
        if (suspensionConfirmee) {
            throw new IllegalStateException("une suspension confirmée ne se lève pas");
        }
        this.etat = etatAvantSuspension;
    }

    /** La suite d'une suspension confirmée reste la question ouverte Q4. */
    public void confirmerSuspension() {
        exigerEtat(EtatDossier.INDEMNISATION_SUSPENDUE);
        this.suspensionConfirmee = true;
    }

    /** Calculée par le domain service CalculIndemnite. */
    public Montant baseIndemnite() {
        return CALCUL.base(sinistre.garantie(), responsabilite, rapport, facture);
    }

    /** La franchise se connaît avant l'indemnité. */
    public Franchise franchiseApplicable(List<BaremeFranchises> baremes) {
        exigerDeclaration();
        TiersIdentifie tiers = declaration.constat() != null ? declaration.constat().tiers() : null;
        Garage garage = facture != null ? facture.garage() : null;
        return CALCUL.franchise(sinistre, garage, responsabilite, tiers, baremes);
    }

    /** A7, A8, A9, A12. H8 : chez un réparateur agréé à franchise nulle, le choix vaut accord. */
    public Montant proposerIndemnite(List<BaremeFranchises> baremes, LocalDate date) {
        exigerNonSuspendue();
        boolean apresContestation = etat == EtatDossier.MONTANT_CONTESTE && !contreExpertiseDemandee();
        if (etat != EtatDossier.EN_INSTRUCTION && !apresContestation) {
            throw new IndemniteRefusee("le dossier ne permet pas de proposer un montant : " + etat);
        }
        if (expertiseObligatoire() && rapport == null) {
            throw new IndemniteRefusee(
                    "une expertise est obligatoire si les dommages sont estimés à plus de 1 500 €");
        }
        Montant base = baseIndemnite();
        Franchise franchise = franchiseApplicable(baremes);
        Montant indemnite = CALCUL.indemnite(base, franchise);
        Contestation contestation = proposition != null ? proposition.contestation() : null;
        this.proposition = new MontantPropose(indemnite, date, contestation);
        boolean choixVautAccord = rapport == null && facture != null && facture.garage().estAgree()
                && franchise.equals(Franchise.AUCUNE) && contestation == null;
        if (choixVautAccord) {
            this.accord = new Accord(facture.date(), OrigineAccord.CHOIX_REPARATEUR_AGREE);
            this.etat = EtatDossier.ACCORD_DONNE;
        } else {
            this.etat = EtatDossier.MONTANT_PROPOSE;
        }
        return indemnite;
    }

    /** A10. H2 : seul ce geste donne l'accord, le silence ne fait rien. */
    public void accepterMontant(LocalDate date) {
        exigerNonSuspendue();
        exigerEtat(EtatDossier.MONTANT_PROPOSE);
        this.accord = new Accord(date, OrigineAccord.ACCEPTATION);
        this.etat = EtatDossier.ACCORD_DONNE;
    }

    /** A11. H9 : la contestation reste portée par le montant proposé. */
    public void contesterMontant(LocalDate date, Demande contreExpertise) {
        exigerNonSuspendue();
        if (proposition == null) {
            throw new ContestationRefusee("aucun montant proposé à contester");
        }
        if (etat != EtatDossier.MONTANT_PROPOSE && etat != EtatDossier.MONTANT_CONTESTE) {
            throw new ContestationRefusee("le montant ne peut plus être contesté : " + etat);
        }
        this.proposition = proposition.contester(new Contestation(date, contreExpertise));
        this.etat = EtatDossier.MONTANT_CONTESTE;
    }

    /** A10, A16 : le montant versé est le montant proposé, rien d'autre. */
    public void verser(Assure assure, LocalDate date) {
        exigerNonSuspendue();
        exigerEtat(EtatDossier.ACCORD_DONNE);
        Garage garage = facture != null ? facture.garage() : null;
        Versement nouveau = Versement.pour(proposition.indemnite(), assure, garage, date);
        if (!nouveau.estDansLeDelai(accord)) {
            throw new DelaiVersementDepasse(
                    "l'indemnité est versée sous 30 jours après l'accord de l'assuré");
        }
        this.versement = nouveau;
        this.etat = EtatDossier.VERSE;
    }

    /** Résultat traduit par l'ACL de PaySûr. Un virement rejeté est à refaire : l'accord reste. */
    public void enregistrerResultatVersement(ResultatVersement resultat) {
        exigerEtat(EtatDossier.VERSE);
        this.versement = versement.avecResultat(resultat);
        if (resultat == ResultatVersement.REJETE) {
            this.etat = EtatDossier.ACCORD_DONNE;
        }
    }

    /** A2 : seul le gestionnaire du dossier décide d'un refus. */
    public void refuser(GestionnaireId auteur) {
        exigerDossierEnCours();
        if (!gestionnaire.equals(auteur)) {
            throw new IllegalStateException("seul le gestionnaire du dossier décide d'un refus");
        }
        this.etat = EtatDossier.REFUSE;
    }

    /** A18 : doublon ou déclaration retirée. */
    public void classerSansSuite() {
        exigerDossierEnCours();
        this.etat = EtatDossier.CLASSE_SANS_SUITE;
    }

    /** A15. Le fait qui déclenche la clôture reste la question ouverte Q13. */
    public void cloturer() {
        if (etat != EtatDossier.VERSE && etat != EtatDossier.REFUSE
                && etat != EtatDossier.CLASSE_SANS_SUITE) {
            throw new IllegalStateException("le dossier ne peut pas être clôturé : " + etat);
        }
        this.etat = EtatDossier.CLOTURE;
    }

    private void retenirResponsabilite(Responsabilite responsabilite, LocalDate date) {
        this.responsabilite = Objects.requireNonNull(responsabilite);
        this.dateResponsabilite = Objects.requireNonNull(date);
    }

    private void suspendre(MotifSuspicion motif, LocalDate date) {
        this.suspicion = new SuspicionFraude(motif, date);
        this.etatAvantSuspension = etat;
        this.etat = EtatDossier.INDEMNISATION_SUSPENDUE;
    }

    private boolean contreExpertiseDemandee() {
        return proposition != null && proposition.contestation() != null
                && proposition.contestation().contreExpertise() == Demande.DEMANDEE;
    }

    private void exigerDeclaration() {
        if (declaration == null) {
            throw new IllegalStateException("aucune déclaration enregistrée");
        }
    }

    private void exigerEtat(EtatDossier attendu) {
        if (etat != attendu) {
            throw new IllegalStateException("état attendu : " + attendu + ", état réel : " + etat);
        }
    }

    private void exigerNonSuspendue() {
        if (etat == EtatDossier.INDEMNISATION_SUSPENDUE) {
            throw new IndemnisationSuspendue(
                    "suspicion de fraude : indemnisation suspendue (équipe vol et fraude)");
        }
    }

    private void exigerDossierEnCours() {
        if (etat == EtatDossier.VERSE || etat == EtatDossier.REFUSE
                || etat == EtatDossier.CLASSE_SANS_SUITE || etat == EtatDossier.CLOTURE) {
            throw new IllegalStateException("le dossier n'est plus en cours : " + etat);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DossierSinistre that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
