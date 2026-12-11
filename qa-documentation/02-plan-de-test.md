# 02 — Plan de test

| | |
|---|---|
| **Projet** | E-Shop QA Case Study — API v1.0.0 |
| **Références** | Stratégie de test (01), règles métier (README projet) |
| **Période** | Phase 2 — semaines 5 et 6 de la roadmap |
| **Rédaction** | Équipe QA |
| **Statut** | Approuvé |

---

## 1. Objectif du plan

Planifier l'exécution de la campagne de test manuelle de l'API E-Shop :
périmètre par module, volumétrie de cas, planning, ressources et critères
de décision.

## 2. Périmètre testé

| Module | Endpoints concernés | Règles métier |
|---|---|---|
| AUTH | `POST /api/auth/register`, `POST /api/auth/login` | — |
| PROD | `GET/POST/PUT/DELETE /api/products[...]` | R1, R8 |
| CART | `GET/POST/PUT/DELETE /api/cart[...]` | R2, R3 |
| ORD | `POST /api/orders`, `GET /api/orders[...]` | R4, R5, R6, R7 |
| SEC | Toutes routes protégées, JWT | R7, R8 |

## 3. Volumétrie prévisionnelle

| Module | Cas de test prévus | Priorité |
|---|---|---|
| AUTH | 25 | Haute |
| PROD | 40 | Moyenne |
| CART | 30 | Haute |
| ORD | 35 | Haute |
| SEC | 20 | Haute |
| **Total** | **environ 150** | |

Répartition par type : 50 % nominal, 25 % négatif / limite,
15 % sécurité, 10 % robustesse.

## 4. Planning

| Jour | Activité |
|---|---|
| S5 — J1 | Rédaction des cas AUTH + PROD, mise à jour de la matrice |
| S5 — J2 | Rédaction des cas CART + ORD + SEC |
| S5 — J3 | Exécution campagne AUTH + PROD, rapports de bug |
| S5 — J4 | Exécution campagne CART + ORD, rapports de bug |
| S5 — J5 | Exécution campagne SEC, tests exploratoires |
| S6 — J1 | Traitement des bugs : clarification, re-tests |
| S6 — J2 | Campagne de non-régression sur bugs corrigés |
| S6 — J3 | Mise à jour de la matrice de traçabilité |
| S6 — J4 | Rédaction du rapport de test final |
| S6 — J5 | Revue, restitution, archivage des livrables |

## 5. Environnement et données de test

| Élément | Valeur |
|---|---|
| Serveur | Local — `mvn spring-boot:run` (port 8080) |
| Base | H2 en mémoire (reset au démarrage) |
| Outils | Swagger UI, Postman, curl |
| Comptes | `admin@eshop.com` / `admin123` — `client@eshop.com` / `client123` |
| Catalogue | 10 produits de démonstration (stocks connus) |
| Données créées | Comptes de test additionnels, paniers et commandes éphémères |

> ⚠️ La base est reinitialisee a chaque demarrage : re-executez le jeu de
> donnees (automatique) et documentez les donnees creees dans chaque cas
> de test pour rendre les tests reproductibles.

## 6. Organigramme des rôles

| Rôle | Responsabilité |
|---|---|
| Testeur | Rédaction et exécution des cas, rapports de bug |
| Développeur | Correction des bugs confirmés |
| Testeur (re-test) | Vérification des corrections, non-régression |

(Sur ce projet portfolio, ces rôles sont tenus par la même personne —
le formalisme reste le même qu'en équipe.)

## 7. Critères d'entrée

- [ ] Application démarrant sans erreur
- [ ] Règles métier et documentation Swagger disponibles
- [ ] Cas de test rédigés et relus (statut « À faire »)
- [ ] Matrice de traçabilité initialisée

## 8. Critères de sortie

- [ ] 100 % des cas exécutés avec un statut final
- [ ] 100 % des règles métier couvertes par au moins un cas
- [ ] Tous les bugs Bloquants / Critiques détectés sont rapportés
- [ ] Rapport de test final rédigé et signé

## 9. Livrables attendus

1. Tableur de cas de test complété (`03-cas-de-test.xlsx`)
2. Rapports de bug (`04-rapports-de-bugs/BUG-XXX-*.md`)
3. Matrice de traçabilité à jour (`05-matrice-de-tracabilite.csv`)
4. Rapport de test final (`06-rapport-de-test-final.md`)
