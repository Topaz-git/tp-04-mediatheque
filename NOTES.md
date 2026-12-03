# MED-401 - Rapport Allure

Allure a montré un test instable dans l'onglet **Behaviors/Behaviors** avec une marque
**Status changed after retry** et des entrées dans **Retries/Tentatives**. Son échec
aléatoire venait de `dix_jours_de_retard_sur_un_livre_coutent_1_40` :
`CalculateurPenalitesTest` choisissait la catégorie de l'adhérent avec
`new Random().nextInt(...)`. Pour un enfant, la pénalité doit être nulle alors que le
test attendait `1.40 €`; il était donc un test différent à chaque exécution.

Le test a été corrigé en utilisant explicitement `Categorie.ADULTE`, une donnée
déterministe adaptée au montant attendu. Le reste de la branche de catégorie enfant
reste couvert par le test dédié `un_enfant_ne_paie_jamais_de_penalite`.

La CI restait verte grâce à `<rerunFailingTestsCount>2</rerunFailingTestsCount>` dans
la configuration du plugin Maven Surefire: Maven exécutait automatiquement une nouvelle
tentative après un échec, masquant ainsi l'instabilité si une exécution suivante passait.

# MED-402 : essai de tendance 1