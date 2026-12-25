# Anti-gaspi
Prérequis : JDK 17, Maven, Tomcat 10.1, MySQL (utilisateur root, mot de passe vide ; sinon modifier persistence.xml).
1. `mvn package`
2. Copier `target/antigaspi.war` dans `webapps/` de Tomcat.
3. Ouvrir http://localhost:8080/antigaspi

Comptes de test (mot de passe test1234) : admin@test.ma, commerce@test.ma, client@test.ma
Les tables et les données de démonstration sont créées au premier lancement.

## Présentation
Application de réservation de paniers invendus. Rôles : Admin, Commerçant, Client.
Architecture : JSP, Servlets, services, DAO, JPA. Script : sql/antigaspi.sql. UML : docs/uml.md.
