# 03 — Guide de rédaction des cas de test

## Anatomie d'un cas de test

| Champ | Rôle | Exemple |
|---|---|---|
| **ID** | Identifiant unique | `TC-ORD-010` |
| **Module** | Zone fonctionnelle | ORD |
| **Type** | Nominal / Négatif / Limite / Sécurité / Robustesse | Limite |
| **Priorité** | Haute / Moyenne / Basse | Haute |
| **Règle** | Règle métier vérifiée (README) | R5 |
| **Titre** | Une phrase, verbe d'action | « Total commande multiplie la quantite » |
| **Prérequis** | État de départ | Client connecte, panier contenant 3x Souris |
| **Données** | Valeurs utilisees | produit id=4 (349,00 DH), qty=3 |
| **Étapes** | Marche a suivre numerotee | 1. ... 2. ... 3. ... |
| **Resultat attendu** | Observable, verifiable, precis | `totalAmount` = 1 047,00 |
| **Statut** | Voir liste dans le README du dossier | À faire |
| **Commentaire** | Ecarts, liens vers bugs | BUG-002 |

## Les 5 regles d'or

1. **Un comportement principal par cas.** Si un cas verifie deux choses,
   coupez-le en deux : quand l'un echoue, l'autre reste mesurable.
2. **Un resultat attendu observable.** Pas « ca marche » mais
   « reponse 201, `quantity` = 3, `total` = 1 047,00 ».
3. **Des etapes atomiques.** Une action par etape, executables par quelqu'un
   d'autre que vous.
4. **Des donnees explicites.** « Un produit existant » ne suffit pas :
   « produit id=4, prix 349,00 DH, stock 50 ».
5. **Derivez des regles metier, pas du code.** Chaque cas reference une
   regle (R1 a R8) ou une fonction documentee : c'est ce qui rend la
   matrice de tracabilite honnete.

## Comment couvrir les regles metier

Pour chaque regle, pensez aux 4 angles :

| Angle | Question | Type |
|---|---|---|
| Nominal | La regle s'applique-t-elle dans le cas standard ? | Nominal |
| Negatif | Que se passe-t-il quand la regle est violee ? | Négatif |
| Limite | Aux frontieres exactes (0, 1, maximum, vide) ? | Limite |
| Securite | Un autre role / un autre utilisateur peut-il contourner ? | Sécurité |

Exemple pour R2 (« quantite ajoutee >= 1 ») :
- Nominal : ajouter qty=2 → OK
- Limite : ajouter qty=1 → OK ; qty=0 → refuse
- Negatif : ajouter qty=-3 → refuse (400)
- Robustesse : qty=null ou texte → refuse (400)

## Exemple : bien vs mal redige

**Mal redige :**
> Tester l'ajout au panier.

**Bien redige :**

| Champ | Valeur |
|---|---|
| ID | TC-CART-003 |
| Titre | Ajout d'une quantite negative refuse |
| Type / Priorite | Limite / Haute |
| Regle | R2 |
| Prerequis | Client connecte (client@eshop.com), panier vide |
| Donnees | productId=4, quantity=-3 |
| Etapes | 1. `POST /api/cart/items` avec `{"productId":4,"quantity":-3}` |
| Resultat attendu | Reponse **400**, message indiquant que la quantite doit etre superieure ou egale a 1 ; le panier reste vide |

## Sources de cas de test

- Les **8 regles metier** du README (priorite 1)
- La **table des endpoints** (chaque endpoint : nominal, parametres
  invalides, non authentifie)
- Les **cas limites** classiques : vides, null, 0, -1, tres grandes valeurs,
  caracteres speciaux, doublons
- Les **risques** : argent (totaux), stock, confidentialite des donnees
- L'**exploratoire** : transformez chaque bug trouve en cas de test de
  non-regression

> Objectif de la campagne : **150 a 250 cas**. Le CSV/XLSX fournit 25
> exemples pour demarrer — a vous d'etendre module par module.
