# Cas d'utilisation
```mermaid
flowchart LR
 Client --> A([S'inscrire / se connecter]) & B([Chercher un panier]) & C([Réserver / annuler])
 Commercant --> D([Gérer les paniers]) & E([Confirmer un retrait]) & F([Voir statistiques]) & G([Exporter CSV])
 Admin --> H([Gérer utilisateurs]) & I([Gérer commerces])
```
# Diagramme de classes (modèle de données)
```mermaid
classDiagram
 class Utilisateur{Long id; String nom; String email; String motDePasse; String role}
 class Commerce{Long id; String nom; String adresse}
 class Panier{Long id; String titre; BigDecimal prix; int stock; LocalDateTime limiteRetrait}
 class Reservation{Long id; LocalDateTime date; String statut}
 Utilisateur "1" --> "0..1" Commerce : possède
 Commerce "1" --> "*" Panier
 Utilisateur "1" --> "*" Reservation
 Panier "1" --> "*" Reservation
```
