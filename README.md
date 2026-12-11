# 🛒 E-Shop QA Case Study

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-green)
![Tests](https://img.shields.io/badge/tests-JUnit%205%20%C2%B7%20RestAssured%20%C2%B7%20Selenium-blue)
![CI](https://github.com/saadcha/e-shop-qa-case-study/actions/workflows/ci.yml/badge.svg)
![Licence](https://img.shields.io/badge/licence-MIT-lightgrey)

Projet portfolio **Développement + QA** : une API e-commerce Spring Boot,
utilisée comme terrain d'application d'une démarche qualité complète
(plan de test, cas de test, rapports de bugs, tests automatisés).

> **Contexte** : ce dépôt est le livrable central d'une candidature pour un
> premier emploi en QA / Test. La partie applicative sert de spécification
> exécutable ; la documentation QA (branche / dossier dédié) montre la
> capacité à concevoir, exécuter et rapporter des tests.

---

## ✨ Fonctionnalités

- Authentification JWT (inscription, connexion, rôles CLIENT / ADMIN)
- Catalogue produits : liste paginée, recherche par nom, CRUD (ADMIN)
- Panier : ajout, modification de quantité, suppression, vidage
- Commandes : passage de commande depuis le panier, historique, détail
- Documentation API interactive (Swagger UI)
- Erreurs HTTP standardisées avec messages exploitables

---

## 🧱 Stack technique

| Couche | Technologie |
|---|---|
| Langage | Java 21 |
| Framework | Spring Boot 3.3 (Web, Data JPA, Security, Validation) |
| Authentification | JWT (jjwt) |
| Base de données | H2 (mémoire, démo) — driver MySQL fourni |
| Documentation | springdoc-openapi (Swagger UI) |
| Front de démonstration | HTML / CSS / JavaScript (API REST) |
| Tests | JUnit 5, Mockito, RestAssured (API), Selenium (E2E) |
| CI/CD | GitHub Actions |
| Build | Maven |

---

## 🚀 Démarrage rapide

```bash
# Compiler et exécuter les tests
mvn test

# Lancer l'application
mvn spring-boot:run
```

L'application démarre sur `http://localhost:8080`.

| Ressource | URL |
|---|---|
| Front de démonstration | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Console H2 | http://localhost:8080/h2-console (JDBC URL : `jdbc:h2:mem:eshop`) |

### Comptes de démonstration

| Rôle | Email | Mot de passe |
|---|---|---|
| ADMIN | `admin@eshop.com` | `admin123` |
| CLIENT | `client@eshop.com` | `client123` |

---

## 📚 Règles métier (spécification)

> Ces règles sont **la référence pour la rédaction des cas de test** :
> chaque cas de test doit être rattaché à une de ces règles.

1. **Produit** : un produit possède un nom, une description, un prix
   **strictement positif** et un stock **≥ 0**.
2. **Panier** : la quantité ajoutée au panier doit être **≥ 1**.
3. **Total du panier** = Σ (prix unitaire × quantité).
4. **Commande** : une commande est créée à partir du contenu du panier,
   puis le panier est vidé.
5. **Total de la commande** = Σ (prix unitaire × quantité).
6. **Stock** : le stock disponible doit être **suffisant** pour passer la
   commande, et il est **décrémenté** après validation de celle-ci.
7. **Confidentialité** : un client ne peut consulter que **ses propres**
   commandes.
8. **Habilitation** : la création, la modification et la suppression de
   produits sont réservées au rôle **ADMIN**.

---

## 🔗 Endpoints principaux

| Méthode | Endpoint | Accès | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Créer un compte client |
| POST | `/api/auth/login` | Public | Connexion → token JWT |
| GET | `/api/products` | Public | Liste paginée (`keyword`, `page`, `size`) |
| GET | `/api/products/{id}` | Public | Détail d'un produit |
| POST | `/api/products` | ADMIN | Créer un produit |
| PUT | `/api/products/{id}` | ADMIN | Modifier un produit |
| DELETE | `/api/products/{id}` | ADMIN | Supprimer un produit |
| GET | `/api/cart` | Connecté | Voir mon panier |
| POST | `/api/cart/items` | Connecté | Ajouter un article |
| PUT | `/api/cart/items/{itemId}` | Connecté | Modifier une quantité |
| DELETE | `/api/cart/items/{itemId}` | Connecté | Retirer un article |
| DELETE | `/api/cart` | Connecté | Vider le panier |
| POST | `/api/orders` | Connecté | Passer commande |
| GET | `/api/orders` | Connecté | Mes commandes |
| GET | `/api/orders/{id}` | Connecté | Détail d'une commande |

Toutes les routes « Connecté » exigent un en-tête :
`Authorization: Bearer <token>`.

---

## 🧪 Tests automatisés

```bash
# Tests unitaires + tests d'API (RestAssured) — rapides, sans navigateur
mvn test

# Tests E2E (Selenium, interface web, Chrome headless)
mvn test -Pe2e
```

| Suite | Outils | Périmètre |
|---|---|---|
| Tests unitaires | JUnit 5 + Mockito | Services métier |
| Tests d'API | RestAssured | Auth, produits, panier, commandes, sécurité |
| Tests E2E | Selenium | Parcours utilisateur sur le front (connexion, panier, commande) |
| Tests Postman | `tests-api/postman-collection.json` | Campagne API manuelle / démonstration |

Les tests d'API couvrent les règles métier ; ceux en attente de correction
d'un bug connu sont marqués `@Disabled` avec leur identifiant et seront
réactivés après correction (tests de non-régression).

La CI (**GitHub Actions**) exécute les deux suites à chaque push : voir
`.github/workflows/ci.yml`.

---

## 📁 Structure du projet

```
e-shop-qa/
├── src/main/java/com/eshop/
│   ├── config/          # Sécurité, OpenAPI, jeu de données
│   ├── entity/          # Entités JPA (User, Product, Cart, Order...)
│   ├── repository/      # Spring Data JPA
│   ├── security/        # JWT (service + filtre)
│   ├── service/         # Logique métier
│   ├── web/             # Contrôleurs REST
│   │   └── dto/         # Requêtes / réponses
│   └── exception/       # Erreurs standardisées
├── src/main/resources/
│   ├── application.yml
│   └── static/          # Front de démonstration (index.html, app.js, style.css)
├── src/test/java/       # Tests unitaires, API (RestAssured), E2E (Selenium)
├── tests-api/           # Collection Postman
├── qa-documentation/    # Livrables QA (plan de test, cas de test, bugs...)
└── .github/workflows/   # CI GitHub Actions
```

---

## 🧪 Pistes QA (roadmap)

La démarche qualité complète est décrite dans la roadmap du projet :

1. **QA manuelle** : plan de test, 150-250 cas de test, exécution,
   rapports de bugs, matrice de traçabilité → dossier `qa-documentation/`
2. **Automatisation** : JUnit/Mockito (services), RestAssured (API),
   Selenium/Playwright (E2E)
3. **Industrialisation** : GitHub Actions, rapports de test, badges

---

## ⚠️ Note pour les recruteurs

Ce projet est volontairement utilisé comme **support de test** : la
démarche qualité qui l'accompagne (documentation QA, bugs trouvés puis
corrigés, tests automatisés) est aussi importante que le code lui-même.
