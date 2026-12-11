# 📋 Documentation QA — E-Shop QA Case Study

Ce dossier rassemble **l'ensemble des livrables de test** du projet,
conformément à la Phase 2 de la roadmap. Il complète le code source :
le README du projet décrit **ce que l'application doit faire** (règles
métier), ce dossier décrit **comment on prouve qu'elle le fait**.

---

## 📂 Contenu du dossier

| Fichier | Rôle |
|---|---|
| `01-strategie-de-test.md` | Cadre général : objectifs, périmètre, approche, risques |
| `02-plan-de-test.md` | Plan opérationnel : modules, planning, critères d'entrée/sortie |
| `03-guide-cas-de-test.md` | Comment rédiger un bon cas de test (avec exemples) |
| `03-cas-de-test.xlsx` | **Tableur des cas de test** (prêt à remplir, listes déroulantes) |
| `03-cas-de-test.csv` | Version CSV du même tableur (lisible dans Git) |
| `04-rapports-de-bugs/modele-rapport-de-bug.md` | Gabarit de rapport de bug |
| `04-rapports-de-bugs/EXEMPLE-BUG-000.md` | Rapport de bug rempli (exemple fictif) |
| `05-matrice-de-tracabilite.csv` | Exigences ↔ cas de test ↔ résultats |
| `06-rapport-de-test-final.md` | Synthèse de campagne (livrable de fin de Phase 2) |

---

## 🔄 Workflow recommandé

```
Règles métier (README du projet)
        │
        ▼
1. Rédiger les cas de test (03) ──► 150 à 250 cas couvrant les 8 règles
        │
        ▼
2. Exécuter les campagnes (Swagger / Postman)
        │
        ├──► Cas réussi  ──► statut « Réussi » dans 03
        │
        └──► Cas échoué  ──► rapport de bug (04) + statut « Échoué »
        │
        ▼
3. Mettre à jour la matrice de traçabilité (05)
        │
        ▼
4. Rédiger le rapport de test final (06)
```

---

## 🏷️ Conventions

**Identifiants**

- Cas de test : `TC-<MODULE>-<NNN>` avec MODULE ∈ {AUTH, PROD, CART, ORD, SEC}
- Bugs : `BUG-<NNN>` (numérotation continue, jamais réutilisée)

**Statuts d'un cas de test**

`À faire` · `En cours` · `Réussi` · `Échoué` · `Bloqué` · `Non applicable`

**Gravité d'un bug** (impact sur le produit)

| Gravité | Définition |
|---|---|
| 🔴 Bloquant | Le test est impossible ou l'application est inutilisable |
| 🟠 Critique | Fonction clé incorrecte, données/faux financiers, faille de sécurité |
| 🟡 Majeure | Fonction dégradée, contournement possible |
| 🔵 Mineure | Gêne légère, cas rare |
| ⚪ Cosmétique | Typo, mise en forme |

**Priorité d'un bug** (urgence de correction — décidée avec l'équipe)

`Haute` · `Moyenne` · `Basse`

**Statuts d'un bug**

`Nouveau` → `Confirmé` → `En cours de correction` → `Corrigé` → `Vérifié`
(ou `Rejeté` si non reproductible / comportement attendu)

---

## 💡 Conseils

- Rédigez les cas de test **avant** de tester (pas au fur et à mesure) :
  c'est la preuve d'une démarche structurée.
- Exécutez aussi en **exploratoire** : les bugs les plus intéressants
  sortent souvent des sentiers battus — notez-les et transformez-les en
  cas de test de non-régression.
- Un bon rapport de bug **fait gagner du temps au développeur** : pas à pas
  précis = correction rapide = crédibilité du testeur.
