# Notes de code : ce qui coince

Ces notes suivent la section 8.1 du dossier de modélisation.
Les hypothèses H1 à H15 et les questions Q1 à Q13 sont dans sa section 9.

## Règles orphelines : A13, A14, déclenchement de A17

- `CoefficientBonusMalus` ne garde que ses bornes (0,50 à 3,50).
- Les facteurs et le recalcul à l'échéance annuelle ne sont pas codés : ils vivent dans ContratPlus.
  Il n'y a donc pas de vérification A14. L'essai précédent reste dans l'historique Git.
- Le modèle garde le fait utile : `DossierSinistre.dateResponsabilite` (H4).
- La prime impayée et la relance vivent dans ContratPlus. `ContratLu` lit seulement la période de suspension.

## Règles sur plusieurs objets

- **A15** : `DossierSinistre` garde un gestionnaire, `Gestionnaire` compte ses dossiers.
  Les deux appels (`ouvrir`, `cloturer`) sont séparés : rien ne garantit qu'ils restent d'accord.
- **A12** : `HistoriqueSinistres` est donné en entrée. Aucun objet n'est chargé de le construire.
- **A5, A6, A8, A9** : le calcul est sorti dans le domain service `CalculIndemnite`.

## Informations introuvables

- **Jours fériés** : aucun calendrier dans le dossier client. `JoursOuvres` n'exclut que le week-end.
- **ContratPlus** : la relance et la suspension ne sont pas citées dans ce qu'il expose.
- **Date de l'accident de M. Caron** : le récit date la déclaration. `Scenario` prend le 14.
- **ContratPlus** : aucune ACL codée, `ContratLu` est simulé. Celles de PaySûr et d'Expertis sont dans `fr.td.acl`.

## Découpage

Les six contextes sont décrits dans le dossier. Le code garde `fr.td.domaine` pour eux, plus `fr.td.acl`.

## Questions ouvertes visibles dans le code

- **H2 et Q1** : aucune acceptation tacite, aucun délai de silence.
- **Q4** : `confirmerSuspension` laisse le dossier suspendu, la suite n'est pas décidée.
- **Q7** : après un virement rejeté, `verser` garde la date de l'accord : au-delà de 30 jours, il refuse.
- **Q9** : le barème n'a pas de ligne tiers. `baseIndemnite` applique A9, `proposerIndemnite` refuse de donner un chiffre.
- **Q13** : `cloturer` reste une action explicite.
