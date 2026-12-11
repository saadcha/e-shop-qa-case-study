# Modèle — Rapport de bug

> Remplir un fichier par bug : `BUG-NNN-court-titre.md` (ex : `BUG-001-total-commande-incorrect.md`).
> Exemple complet : `EXEMPLE-BUG-000.md`.

---

## BUG-NNN — [Titre court et précis du symptôme]

| | |
|---|---|
| **Date de détection** | AAAA-MM-JJ |
| **Détecté par** | [Nom du testeur] |
| **Environnement** | Local — E-Shop API v1.0.0, H2, [Postman / Swagger / curl] |
| **Module** | AUTH / PROD / CART / ORD / SEC |
| **Cas de test lié** | TC-XXX-NNN (ou « test exploratoire ») |
| **Règle métier violée** | Rn — [texte de la règle] |
| **Gravité** | 🔴 Bloquant / 🟠 Critique / 🟡 Majeure / 🔵 Mineure / ⚪ Cosmétique |
| **Priorité** | Haute / Moyenne / Basse |
| **Statut** | Nouveau |

### Description

[1 à 3 phrases : que se passe-t-il, dans quel contexte, pourquoi c'est un
problème par rapport à la spécification.]

### Préconditions

- [État nécessaire : compte utilisé, données présentes, etc.]

### Pas à pas

1. [Étape 1 — requête précise avec ses données]
2. [Étape 2]
3. [Étape 3]

### Résultat attendu

[Ce que dit la spécification — citer la règle métier.]

### Résultat obtenu

[Ce qui se passe réellement — copier la réponse HTTP / JSON, message d'erreur, valeurs.]

### Données de test

```
[Requête complète : méthode, URL, headers, body — reproductible telle quelle]
```

### Pièces jointes

[Screenshot, extrait JSON, log...]

### Analyse (optionnelle)

[Hypothèse sur la cause racine si elle est visible — appréciée par les devs.]

### Suivi

| Date | Événement |
|---|---|
| AAAA-MM-JJ | Bug créé |
| | |
