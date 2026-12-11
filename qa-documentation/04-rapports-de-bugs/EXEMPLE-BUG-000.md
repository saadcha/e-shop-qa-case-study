# BUG-000 — L'email de confirmation de commande contient un lien non cliquable

> ⚠️ **EXEMPLE FICTIF** — ce rapport ne décrit pas un défaut réel d'E-Shop.
> Il montre le niveau de détail attendu dans vos propres rapports.

| | |
|---|---|
| **Date de détection** | 2026-01-15 |
| **Détecté par** | [Testeur QA] |
| **Environnement** | Local — E-Shop API v1.0.0, H2, Postman v11 |
| **Module** | ORD |
| **Cas de test lié** | TC-ORD-025 |
| **Règle métier violée** | R4 — « une commande est créée à partir du panier » (notification client incluse) |
| **Gravité** | 🟡 Majeure |
| **Priorité** | Moyenne |
| **Statut** | Nouveau |

### Description

Après le passage d'une commande, l'email de confirmation envoyé au client
contient le lien « Suivre ma commande » sous forme de texte brut non
cliquable. Le client ne peut donc pas accéder au suivi depuis l'email,
ce qui dégrade l'expérience post-achat.

### Préconditions

- Compte client existant et vérifié (`client@eshop.com`)
- Panier contenant au moins un article
- Service de messagerie de démonstration actif

### Pas à pas

1. Se connecter avec `client@eshop.com` / `client123`
2. Ajouter 1× « Souris sans fil ergonomique » (id=4) au panier
3. Passer commande (`POST /api/orders`)
4. Ouvrir l'email de confirmation reçu
5. Observer le bloc « Suivre ma commande »

### Résultat attendu

Le lien de suivi est un lien hypertexte cliquable ouvrant la page de
suivi de la commande.

### Résultat obtenu

Le lien apparaît en texte brut (« https://eshop.local/orders/123 ») sans
balise hypertexte ; un clic n'ouvre rien. Le reste de l'email (récapitulatif,
total) est correct.

### Données de test

```
POST /api/orders
Authorization: Bearer <token client>
Body : (vide — commande depuis le panier)

Réponse : 201 Created
{ "id": 123, "status": "PENDING", "totalAmount": 349.00, ... }
```

### Pièces jointes

- `capture-email-confirmation.png` (lien non cliquable surligné)
- Export JSON de la réponse de commande

### Analyse (optionnelle)

Le template d'email utilise probablement le lien en texte brut au lieu
d'une balise `<a href=...>` (voir `OrderConfirmationEmailTemplate`).

### Suivi

| Date | Événement |
|---|---|
| 2026-01-15 | Bug créé — statut Nouveau |
