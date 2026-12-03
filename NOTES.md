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

## MED-403 - Prometheus

Requêtes PromQL à exécuter pendant la charge :

- Débit total en requêtes par seconde : `sum(rate(mediatheque_http_requests_total[1m]))`
- Pourcentage de réponses HTTP 5xx : `100 * (sum(rate(mediatheque_http_requests_total{status=~"5.."}[1m])) or vector(0)) / sum(rate(mediatheque_http_requests_total[1m]))`
- P95 en millisecondes : `1000 * histogram_quantile(0.95, sum by (le) (rate(mediatheque_http_request_duration_seconds_bucket[1m])))`
- Nombre de séries `mediatheque_http_*` : `count({__name__=~"mediatheque_http.*"})`

Mesures visibles sur la capture Prometheus pendant le test :

- Débit : **100,2 requêtes/s**.
- Taux d'erreurs 5xx : **0 %**. La requête initiale n'affichait aucune série, car aucune réponse 5xx n'avait été observée.
- P95 : **4,9985 ms**, soit environ **5,00 ms**.
- Séries après correction des labels : **31** sur la capture. Une seconde mesure est nécessaire pour confirmer que le nombre reste stable pendant une autre charge.
- Séries avant correction des labels : **non mesuré**. La correction était déjà en place lors de cette capture.

## MED-404 - Dashboard et alerte Grafana

Le dashboard versionné dans `monitoring/grafana/dashboards/mediatheque-api.json`
affiche le débit, le taux d'erreurs 5xx et le P95 par route. Grafana 13.3.1 l'a
chargé depuis le dépôt.

La règle `monitoring/grafana/provisioning/alerting/recherche-p95.yml` surveille le
P95 de `/api/documents` et passe en alerte au-dessus de 300 ms pendant une minute.
Grafana 13.3.1 l'a chargée depuis le dépôt.

Résultat du test de régression MED-403, observé le 03/12/2026 (heures approximatives
d'après les captures Grafana) :

- Passage à **Firing** vers **15 h 55** ; le P95 affiché était d'environ **4 650 ms**.
- Retour à **Normal** vers **15 h 58**, après restauration et redémarrage de l'API.
- Après redémarrage, des requêtes de recherche de vérification ont confirmé un P95
  Prometheus de **23,125 ms** (15 h 59).