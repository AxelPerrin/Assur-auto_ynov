package fr.td.indemnisation;

/** État du dossier sinistre : le même pour l'assuré, l'agence et le gestionnaire (priorité 3). */
public enum EtatDossier {
    DECLARE,
    EN_INSTRUCTION,
    EN_EXPERTISE,
    INDEMNISATION_SUSPENDUE,
    MONTANT_PROPOSE,
    MONTANT_CONTESTE,
    ACCORD_DONNE,
    VERSE,
    REFUSE,
    CLASSE_SANS_SUITE,
    CLOTURE
}
