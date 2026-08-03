Test partie 2

Ouvrir 2 terminaux dans le dossier du projet.

Terminal 1 :
IDPERSO_CLIENT_SECRET="secret-local-p2" sh mvnw -f idperso/pom.xml spring-boot:run

Terminal 2 :
GOOGLE_CLIENT_ID="..." GOOGLE_CLIENT_SECRET="..." GITHUB_CLIENT_ID="..." GITHUB_CLIENT_SECRET="..." IDPERSO_CLIENT_SECRET="secret-local-p2" sh mvnw spring-boot:run

Aller sur http://localhost:8080

Cliquer sur Se connecter avec IDPERSO.
Creer un compte si besoin puis se connecter.

Si le profil affiche le nom, le courriel et fournisseur idperso, le test fonctionne.

