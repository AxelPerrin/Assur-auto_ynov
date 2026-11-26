# Notes de code : ce qui coince

Ces notes suivent la section 8.1 du dossier de modélisation.
Les hypothèses H1 à H22 et les questions restées ouvertes sont dans sa section 9.

## Règles orphelines : A13, A14, déclenchement de A17

- `CoefficientBonusMalus` ne garde que ses bornes (0,50 à 3,50).
- Les facteurs et le recalcul à l'échéance annuelle ne sont pas codés : ils vivent dans ContratPlus.
  Il n'y a donc pas de vérification A14. L'essai précédent reste dans l'historique Git.
- Le modèle garde le fait utile : `DossierSinistre.dateResponsabilite` (H4).
- La prime impayée et la relance vivent dans ContratPlus. `ContratLu` lit seulement la période de suspension.

## Règles sur plusieurs objets

- **A15** : `DossierSinistre` garde un gestionnaire, `Gestionnaire` compte ses dossiers.
  Les deux appels (`ouvrir`, `cloturer`) sont séparés : rien ne garantit qu'ils restent d'accord.
- **A12** : décidée par `SuspicionFraude.evaluer` (Vol et fraude). `HistoriqueSinistres` reste donné en entrée.
- **A5, A6, A8, A9** : le calcul est sorti dans le domain service `CalculIndemnite`.

## Informations introuvables

- **Jours fériés** : aucun calendrier dans le dossier client. `JoursOuvres` n'exclut que le week-end.
- **ContratPlus** : la relance et la suspension ne sont pas citées dans ce qu'il expose.
- **Date de l'accident de M. Caron** : le récit date la déclaration. `Scenario` prend le 14.
- **ContratPlus** : son format exact manque. L'ACL `fr.td.indemnisation.acl` suppose un format (H16).

## Découpage

Un package par contexte sous `fr.td` : `declaration`, `indemnisation` (core), `expertise`, `voletfraude`,
`baremes`, `versement`. Chaque ACL est dans un sous-package `acl` du contexte qu'elle protège.
Aucune classe partagée : chaque contexte a ses propres `Montant`, `Nom`, `Garantie`…, et traduit ce
qu'il reçoit d'un autre contexte (par exemple `Garantie.depuis(...)` dans l'Indemnisation).
Seul `DossierSinistreId` passe d'un contexte à l'autre, comme le permet le sujet.
Un mot, deux modèles : `indemnisation.Versement` et `versement.Versement`, liés par `DossierSinistreId`.

## Questions ouvertes visibles dans le code

- **H2 et H21** : aucune acceptation tacite ; le dossier reste en « montant proposé » sans limite automatique.
- **H18** : après `confirmerSuspension`, le gestionnaire peut refuser le dossier.
- **H19** : après un virement rejeté, `verser` garde la date de l'accord : au-delà de 30 jours, il refuse.
- **H22** : la garantie tiers seule n'a pas de franchise (`CalculIndemnite.franchise`).
- **H20** : un dossier versé ne se clôture qu'après la confirmation de PaySûr (`SuiviDuVirement`).
