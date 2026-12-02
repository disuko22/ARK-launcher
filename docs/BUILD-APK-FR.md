# Obtenir l'APK d'ARK-Launcher sans rien installer (GitHub Actions)

Ce guide permet de compiler l'application (avec la fonction « même app plusieurs fois sur l'écran
d'accueil ») directement sur les serveurs de GitHub, puis de télécharger l'APK. Il ne faut qu'un
compte GitHub gratuit et un navigateur.

## 1. Créer votre fork
1. Connectez-vous sur <https://github.com>.
2. Ouvrez <https://github.com/jrs8205/ARK-launcher> et cliquez sur **Fork** (en haut à droite), puis **Create fork**.
3. Vous avez maintenant `https://github.com/VOTRE-NOM/ARK-launcher`.

## 2. Envoyer les modifications dans votre fork
### Méthode A : depuis le navigateur (sans git)
1. Décompressez `modifs-ark-launcher.zip` sur votre ordinateur : vous obtenez les dossiers `.github`, `core`, `feature`, `docs`.
   (Sous Windows/macOS les dossiers commençant par un point peuvent être masqués : activez « afficher les fichiers cachés ».)
2. Dans votre fork, créez d'abord la branche : cliquez sur le menu **main** > tapez `copies-icones` > **Create branch**.
3. Cliquez sur **Add file > Upload files**, glissez-déposez les 4 dossiers décompressés, puis en bas choisissez
   **Commit directly to the copies-icones branch** et **Commit changes**.

### Méthode B : avec git (si vous l'avez)
```bash
git clone https://github.com/VOTRE-NOM/ARK-launcher.git && cd ARK-launcher
git checkout -b copies-icones
git apply /chemin/vers/copies-icones.patch
git add -A && git commit -m "Même application plusieurs fois sur l'accueil" && git push -u origin copies-icones
```

## 3. Lancer la compilation
1. Dans votre fork, onglet **Actions**. Si GitHub demande d'activer les workflows : **I understand my workflows, go ahead and enable them**.
2. À gauche, cliquez sur **Build APK**, puis **Run workflow**.
3. Choisissez la branche **copies-icones**, variante **debug**. Cochez *run_tests* si vous voulez aussi lancer les tests (plus long).
4. Cliquez sur **Run workflow**. Attendez 10 à 20 minutes (pastille jaune, puis verte ✔).
   Une pastille rouge ✘ = échec : ouvrez l'exécution, copiez les dernières lignes d'erreur et envoyez-les-moi, je corrige.

## 4. Télécharger et installer l'APK
1. Ouvrez l'exécution terminée, descendez à **Artifacts** et cliquez sur **ARK-Launcher-apk** (un .zip se télécharge).
2. Décompressez-le : le fichier est `app-debug.apk`.
3. Copiez-le sur le téléphone (câble, e-mail, cloud…), ouvrez-le et autorisez « Installer des applications inconnues » pour l'application utilisée.
4. L'app s'installe sous le nom **ARK-Launcher debug**, à côté de la version officielle (identifiant `…launcher.debug`). Elle a sa propre configuration : choisissez-la comme lanceur par défaut dans Paramètres > Applications > Applications par défaut > Application d'accueil.

Remarques sur la variante debug :
- Chaque compilation est signée avec une clé de test différente. Pour installer une nouvelle compilation par-dessus une précédente, désinstallez d'abord l'ancienne (la configuration de l'accueil est alors perdue : utilisez Sauvegarde/Restauration de l'app).
- Pour des mises à jour sans désinstaller, utilisez la variante **release** (ci-dessous).

## 5. (Optionnel) APK signé « release » avec votre propre clé
Il faut une clé de signature (fichier `.jks`) créée une seule fois avec `keytool` (fourni avec Java) :
```bash
keytool -genkeypair -v -keystore release.jks -alias ark -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 release.jks     # macOS : base64 -i release.jks
```
Dans votre fork : **Settings > Secrets and variables > Actions > New repository secret**, créez :
`KEYSTORE_BASE64` (la sortie de base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS` (ici `ark`), `KEY_PASSWORD`.
Puis relancez **Build APK** avec la variante **release**. Gardez `release.jks` et ses mots de passe : ils sont nécessaires pour toutes les mises à jour futures.
Cet APK n'a pas la signature de l'auteur : il ne peut pas remplacer la version officielle ou F-Droid (désinstallez-la d'abord).

## 6. Utiliser la fonction ajoutée
- **Depuis le tiroir d'applications** : maintenez le doigt sur une application déjà présente sur l'accueil > **Ajouter une copie à l'écran d'accueil**.
- **Par glisser-déposer** : faites glisser depuis le tiroir une application qui est déjà sur l'accueil vers une case libre : une copie est créée, l'original ne bouge pas.
- Chaque copie se déplace, se supprime (menu de l'icône) et se sauvegarde indépendamment. Le menu « Retirer de l'accueil » du tiroir enlève une icône à la fois.
