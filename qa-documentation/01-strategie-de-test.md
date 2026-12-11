# 01 — Stratégie de test

| | |
|---|---|
| **Projet** | E-Shop QA Case Study |
| **Version** | 1.0 |
| **Rédaction** | Équipe QA |
| **Date** | Phase 2 de la roadmap |
| **Statut** | Approuvé |

---

## 1. Objectifs

- Vérifier que l'API E-Shop respecte les **8 règles métier** du README et
  les spécifications fonctionnelles (endpoints).
- Détecter les défauts fonctionnels, de sécurité et de données avant la
  mise à disposition du projet.
- Constituer une **base de non-régression** réutilisable (cas de test +
  futurs tests automatisés de la Phase 3).
- Démontrer une démarche qualité professionnelle : planifiée, traçable,
  documentée.

## 2. Périmètre

### Dans le périmètre

| Module | Fonctions |
|---|---|
| AUTH | Inscription, connexion, émission/validation du token JWT |
| PROD | Liste paginée, recherche, détail, création/modification/suppression (ADMIN) |
| CART | Consultation, ajout, modification de quantité, suppression, vidage |
| ORD | Passage de commande, historique, détail |
| SEC | Habilitations (rôles), protection des routes, confidentialité des commandes |

### Hors périmètre (cette campagne)

- Tests de charge et de performance (outils dédiés, campagne séparée)
- Compatibilité multi-navigateurs exhaustive (API uniquement — pas d'IHM)
- Paiement réel, emails, facturation (non implémentés)
- Haute disponibilité / reprise après incident

## 3. Niveaux et types de test

| Niveau | Type | Outil | Responsable |
|---|---|---|---|
| Tests unitaires | Services métier | JUnit 5 + Mockito | Développement |
| Tests d'intégration | API REST | Postman / curl | QA |
| Tests système | Parcours bout en bout | Postman (collections) | QA |
| Tests de sécurité | Habilitations, JWT, IDOR | Postman | QA |

**Types de test appliqués** : fonctionnels (nominal), négatifs,
**limites/frontières**, sécurité, non-régression, robustesse (données
invalides, cas vides).

## 4. Approche

1. **Tests scriptés** : cas de test rédigés à l'avance à partir des règles
   métier (matrice de traçabilité exigence ↔ cas).
2. **Tests exploratoires** : sessions libres de 30-60 min par module pour
   trouver l'inattendu.
3. **Orientation risques** : priorité aux parcours financiers (panier,
   total commande, stock) et à la confidentialité (données clients).

## 5. Environnement de test

| Élément | Valeur |
|---|---|
| Application | E-Shop API v1.0.0 (locale, `mvn spring-boot:run`) |
| Base de données | H2 en mémoire (remise à zéro à chaque démarrage) |
| Outils client | Swagger UI, Postman, curl |
| Comptes de test | `admin@eshop.com` / `admin123`, `client@eshop.com` / `client123` |
| Données | Jeu de démonstration (10 produits) + données créées par les tests |

## 6. Gestion des défauts

- Chaque anomalie reproductible fait l'objet d'un **rapport de bug**
  (modèle dans `04-rapports-de-bugs/`).
- Gravité et priorité définies dans le README de ce dossier.
- Vie du bug : `Nouveau → Confirmé → En cours de correction → Corrigé → Vérifié`.
- Un bug est **Vérifié** uniquement après re-test du scénario + test de
  non-régression autour du périmètre corrigé.

## 7. Critères d'entrée

- Build démarrant sans erreur (`mvn spring-boot:run`)
- Spécification disponible (règles métier + documentation Swagger)
- Environnement de test opérationnel, comptes de test créés
- Cas de test rédigés et relus

## 8. Critères de sortie

- 100 % des cas de test exécutés (statut renseigné)
- 100 % des règles métier couvertes (matrice de traçabilité complète)
- Aucun bug 🔴 Bloquant / 🟠 Critique **non rapporté** ; leur statut est
  connu (corrigés ou acceptés avec justification)
- Rapport de test final rédigé et diffusé

## 9. Risques

| Risque | Impact | Mitigation |
|---|---|---|
| Base H2 remise à zéro à chaque démarrage | Données de test perdues | Scripter la création des données, re-seed au démarrage |
| Planning serré (2 semaines) | Cas de test peu approfondis | Prioriser par risque (ORD, SEC d'abord) |
| Spécification ambiguë | Défauts « faux positifs » | Clarifier avec le dev avant rapport, citer la règle exacte |

## 10. Livrables

- Plan de test (ce document + `02-plan-de-test.md`)
- Tableur de cas de test (`03-cas-de-test.xlsx`)
- Rapports de bug (`04-rapports-de-bugs/`)
- Matrice de traçabilité (`05-matrice-de-tracabilite.csv`)
- Rapport de test final (`06-rapport-de-test-final.md`)
