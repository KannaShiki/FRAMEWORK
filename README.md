# Application web patients — framework `mg.itu.etu004361`

Cette application utilise la version du framework fournie dans `lib/framework.jar`.
Le framework n'est pas inclus dans `src/main/java` : les contrôleurs et les utilitaires
doivent utiliser les classes `mg.itu.etu004361.*` du JAR.

## Modules

- Authentification et tableau de bord.
- Module `Exemple` : CRUD, validation et téléversement de fichiers.
- Module patients : gestion par les médecins, fiche publique et fiche complète selon le rôle.
- API JSON pour les exemples et les patients.
- Site PHP `htdocs/patient/` utilisé par les QR codes.
- Générateur autonome de QR codes : `./qrcode.sh <login> <motDePasse>`.

Les rôles disponibles sont `ADMIN`, `USER`, `MEDECIN` et `PATIENT`.
Comptes de départ : `admin/admin123`, `user/user123`, `medecin/medecin123`,
`patient1/patient123` (fiche patient n°1).

## Pré-requis

- Java 21 ou plus et PostgreSQL (le JAR framework est compilé pour Java 21).
- **Tomcat 9** : le JAR utilise `javax.servlet.*`. Tomcat 10+ utilise `jakarta.servlet.*`
  et n'est pas compatible avec cette version du framework.
- Les dépendances de `lib/` décrites dans [lib/LISEZMOI.txt](lib/LISEZMOI.txt).

Si plusieurs versions de Java sont installées, définir `JAVA_HOME` sur le JDK 21+
avant de lancer les scripts ; ils utilisent ce même JDK pour compiler et exécuter.

## Démarrage

1. Créer la base : `createdb appdb && psql -d appdb -f sql/schema.sql`.
2. Vérifier les paramètres PostgreSQL et `upload-path` dans `src/main/xml/web.xml`.
3. Déployer dans Tomcat 9 :
   ```sh
   ./deploy.sh
   ```
   Pour un Tomcat installé ailleurs : `TOMCAT=/chemin/tomcat9 ./deploy.sh`.
   L'application sera disponible sur `http://localhost:8080/app`.
4. (Optionnel) Installer `htdocs/patient/` dans Apache pour utiliser le frontend PHP.
   Les QR codes ouvrent directement la fiche Java sur Tomcat.
5. Pour écrire les QR codes, créer le dossier accessible en écriture :
   ```sh
   sudo mkdir -p /usr/local/cdn
   sudo chown -R "$USER":"$USER" /usr/local/cdn
   ```
   Tomcat doit également pouvoir écrire dans ce dossier.

Un patient reçoit son QR code lors de sa création. Le QR ouvre directement la fiche
Java, par exemple `http://192.168.1.20:8080/app/patient/fiche?id=1`. Par défaut,
l'adresse IPv4 du PC est détectée au moment où le QR est généré. Le téléphone doit
être sur le même réseau Wi-Fi et pouvoir joindre Tomcat sur le port 8080.

Pour créer les QR manquants :

```sh
./qrcode.sh medecin medecin123
```

Une IP encodée dans un QR ne peut pas se mettre à jour toute seule : après un
changement de Wi-Fi ou d'adresse IP, régénère explicitement les QR :

```sh
QR_BASE_URL=auto QR_REGENERER=1 ./qrcode.sh medecin medecin123
```

Les QR déjà imprimés doivent alors être réimprimés. Sans `QR_REGENERER=1`, les
fichiers existants restent inchangés.

Variables : `QR_BASE_URL` (`auto` par défaut, ou un nom d'hôte/une URL `http(s)`),
`QR_PORT` (8080), `QR_APP_PATH` (`/app`), `QR_REGENERER` (`0` par défaut, `1` pour
remplacer explicitement les fichiers existants), `CDN_DIR` (défaut `/usr/local/cdn`)
et `QR_API_URL` (défaut `http://localhost:8080/app`).

Pour les QR créés automatiquement par Tomcat à la création d'un patient,
`QR_BASE_URL` est détecté dans le processus Tomcat. `QR_PORT` et `QR_APP_PATH`
peuvent être définis dans son environnement s'ils diffèrent de `8080` et `/app`.

## Structure

```text
deploy.sh                      compile avec lib/framework.jar et déploie dans Tomcat
lib/                           framework.jar et bibliothèques nécessaires
sql/schema.sql                 schéma et comptes de départ
src/main/java/app/             contrôleurs, services, DAO, modèles et utilitaires
src/main/webapp/WEB-INF/views/ vues JSP
src/main/xml/web.xml           configuration du framework et de l'application
src/tools/java/                 programme autonome de génération des QR codes
htdocs/patient/                 frontend PHP pour les pages ouvertes par QR
```

Les classes applicatives compilées sont placées dans `WEB-INF/classes` afin que le
scanner du framework les trouve. `deploy.sh` ajoute `lib/framework.jar` ainsi que
les dépendances applicatives à `WEB-INF/lib`; l'API Servlet est fournie par Tomcat.

## Routes importantes

Les routes du framework sont littérales (pas de variables de chemin) :

| Route backend | Usage |
|---|---|
| `/patient/liste` | Liste des patients (médecin) |
| `/patient/fiche?id=12` | Fiche patient (destination directe du QR) |
| `/api/patients` | Liste JSON (médecin, utilisée par `qrcode.sh`) |
| `/api/patient?id=12` | Fiche JSON filtrée selon la session |
| `/api/exemples` | Liste JSON des exemples |

Le QR pointe directement vers `/app/patient/fiche?id=12` sur Tomcat, pas vers le
frontend Apache/PHP.

## Conventions de cette version du framework

- Contrôleurs : `mg.itu.etu004361.annotation.Controller`, `UrlMapping`, `Auth`,
  `Singleton` et `WebAPI`.
- Une route se déclare avec `@UrlMapping(value = "/route", method = "GET")`
  (ou `"POST"`). Le binding des paramètres par leur nom nécessite `javac -parameters`,
  déjà utilisé par `deploy.sh`.
- Les paramètres `Session` et `MapFile` viennent de `mg.itu.etu004361`.
  Les attributs de session sont lus et écrits avec `getAttribute` et `setAttribute`.
- `auth-session-key` dans `web.xml` configure la clé d'authentification
  (`utilisateur` dans ce projet). Les contrôles de rôles du JAR lisent la clé
  `auth.role`; les rôles sont enregistrés sous cette clé.
- `@WebAPI` indique une réponse JSON. `ModelAndView` de l'application est un petit
  adaptateur autour de `mg.itu.etu004361.ModelAndView`.
- La suppression passe par POST. Les dates sont transmises comme chaînes `AAAA-MM-JJ`.
- Les contrôleurs annotés `@Singleton` sont partagés entre les requêtes : ne pas y
  conserver d'état propre à un utilisateur.

## Ajouter un module

Prendre `Exemple` comme modèle : ajouter la table dans `sql/schema.sql`, puis le
modèle, le DAO, le service, le contrôleur et les vues JSP. Ajouter le lien au menu
dans `src/main/webapp/WEB-INF/views/includes/header.jsp`. Les contrôleurs doivent
utiliser les annotations et types présents dans `lib/framework.jar`.
