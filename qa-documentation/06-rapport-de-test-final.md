# 06 — Rapport de test final

> Modèle à compléter en fin de campagne (S6 — J4). C'est **le document que
> vous présenterez en entretien** : chiffres précis, analyse courte,
> recommandation claire.

---

# Rapport de test — E-Shop QA Case Study (API v1.0.0)

| | |
|---|---|
| **Période de campagne** | [dates] |
| **Rédaction** | [Nom], testeur QA |
| **Date du rapport** | AAAA-MM-JJ |
| **Version du document** | 1.0 |

## 1. Résumé exécutif

[3-5 lignes : résultat global de la campagne, qualité perçue du produit,
décision recommandée (Go / No-Go / Go avec réserves).]

> Exemple : « La campagne a porté sur 152 cas de test couvrant les 8 règles
> métier. 138 cas sont conformes (90,8 %). 11 bugs ont été détectés dont
> 2 critiques (calcul financier, confidentialité). Recommandation : Go
> avec réserves après correction des bugs critiques. »

## 2. Périmètre et approche

- Périmètre testé : [rappel des modules]
- Périmètre non testé : [perf, navigateurs, etc.]
- Approche : tests scriptés (matrice de traçabilité) + exploratoire

## 3. Exécution des tests

| Module | Cas prévus | Exécutés | Réussis | Échoués | Bloqués | Taux de réussite |
|---|---|---|---|---|---|---|
| AUTH | | | | | | |
| PROD | | | | | | |
| CART | | | | | | |
| ORD | | | | | | |
| SEC | | | | | | |
| **Total** | | | | | | |

Taux global de réussite = réussis / exécutés = ____ %

## 4. Analyse des défauts

| Gravité | Détectés | Corrigés | Vérifiés | Rejetés | Ouverts |
|---|---|---|---|---|---|
| 🔴 Bloquant | | | | | |
| 🟠 Critique | | | | | |
| 🟡 Majeure | | | | | |
| 🔵 Mineure | | | | | |
| ⚪ Cosmétique | | | | | |
| **Total** | | | | | |

### Bugs les plus significatifs

| ID | Titre | Gravité | Statut | Impact |
|---|---|---|---|---|
| BUG-00X | | | | |

[Tendances observées : ex. « les défauts se concentrent sur le calcul des
totaux — suggérer une revue ciblée du module OrderService ».]

## 5. Couverture

- Règles métier couvertes : ___ / 8 (voir `05-matrice-de-tracabilite.csv`)
- Endpoints couverts : ___ / 15
- Cas de test ajoutés en cours de campagne (exploratoire) : ___

## 6. Risques résiduels

| Risque | Probabilité | Impact | Commentaire |
|---|---|---|---|
| | | | |

## 7. Conclusion et recommandation

- **Recommandation** : ☐ Go ☐ Go avec réserves ☐ No-Go
- **Conditions** : [ex. « correction et vérification des bugs BUG-00X et BUG-00Y avant mise à disposition »]
- **Suites prévues** : non-régression après corrections, automatisation
  des cas critiques (Phase 3)

## 8. Annexes

- Cas de test : `03-cas-de-test.xlsx`
- Rapports de bug : `04-rapports-de-bugs/`
- Matrice de traçabilité : `05-matrice-de-tracabilite.csv`
