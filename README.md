# EcolePlus

Application Android (Java) destinée aux étudiants d'une école : authentification par e-mail via Firebase, réinitialisation du mot de passe, puis un tableau de bord avec menu latéral (accueil, compte, emploi du temps, ressources).

> Projet en cours de développement : l'authentification et la navigation sont fonctionnelles, les écrans du tableau de bord sont encore des pages d'attente.

![Android](https://img.shields.io/badge/Android-API%2023--34-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-8-ED8B00?logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-8.7-02303A?logo=gradle&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth-FFCA28?logo=firebase&logoColor=black)
![Material](https://img.shields.io/badge/Material%20Components-1.12.0-757575?logo=materialdesign&logoColor=white)

## Fonctionnalités

- **Connexion** par e-mail / mot de passe avec Firebase Authentication
- **Mot de passe oublié** : envoi d'un e-mail de réinitialisation via Firebase
- **Tableau de bord** avec `DrawerLayout` + `NavigationView` et navigation par fragments :
  - Accueil
  - Compte
  - Emploi du temps
  - Ressources
  - Déconnexion (entrée de menu présente, ramène pour l'instant à l'accueil)

Il n'y a pas d'écran d'inscription : les comptes sont à créer dans la console Firebase.

## Stack technique

| Élément | Version |
|---------|---------|
| Langage | Java (source/target 1.8) |
| Android Gradle Plugin | 8.6.0 |
| Gradle Wrapper | 8.7 |
| compileSdk / targetSdk | 34 |
| minSdk | 23 |
| Firebase BoM | 33.4.0 (Firebase Auth, Firestore déclaré en dépendance) |
| AndroidX AppCompat | 1.7.0 |
| Material Components | 1.12.0 |
| ConstraintLayout | 2.1.4 |

View Binding est activé. Polices embarquées : Lexend et Gabarito.

## Architecture

```
EcolePlusProject/
├── build.gradle / settings.gradle
├── gradle/libs.versions.toml          # catalogue de versions
└── app/
    ├── build.gradle
    ├── google-services.json           # configuration Firebase
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/project/ecoleplus/
        │   ├── MainActivity.java            # écran de connexion (activité de lancement)
        │   ├── ForgetPasswordActivity.java  # réinitialisation du mot de passe
        │   ├── DashboardActivity.java       # menu latéral + conteneur de fragments
        │   ├── Home.java                    # fragment Accueil
        │   ├── Account.java                 # fragment Compte
        │   ├── Calendar.java                # fragment Emploi du temps
        │   └── Ressource.java               # fragment Ressources
        └── res/
            ├── layout/   # activitymain, activity_forget_password, dashboard_activity, header, fragment_*
            ├── menu/     # menu du tiroir de navigation
            └── font/     # Lexend, Gabarito
```

Parcours : `MainActivity` (connexion) → `DashboardActivity` (fragments) ; `MainActivity` → `ForgetPasswordActivity` → retour à la connexion.

## Prérequis

- Android Studio (version compatible AGP 8.6)
- JDK 17 (requis par AGP 8.x)
- Un émulateur ou un appareil Android 6.0 (API 23) ou plus récent
- Un projet Firebase avec l'authentification **E-mail/Mot de passe** activée

## Installation et lancement

1. Cloner le dépôt :
   ```bash
   git clone https://github.com/SaadEssfali/EcolePlusProject.git
   cd EcolePlusProject
   ```
2. Pour utiliser votre propre backend : créer une application Android dans la console Firebase avec le package `com.project.ecoleplus`, télécharger le fichier `google-services.json` et remplacer celui présent dans `app/`.
3. Activer le fournisseur **E-mail/Mot de passe** dans Firebase Authentication et créer un ou plusieurs utilisateurs de test.
4. Ouvrir le projet dans Android Studio et lancer la configuration `app`, ou en ligne de commande :
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug   # avec un appareil / émulateur connecté
   ```

## Pistes d'amélioration

- Implémenter le contenu des écrans Accueil, Compte, Emploi du temps et Ressources (par exemple avec Firestore, déjà déclaré en dépendance)
- Brancher l'entrée « Log out » sur `FirebaseAuth.signOut()` et rediriger vers l'écran de connexion
- Afficher le message d'erreur Firebase en cas d'échec de la réinitialisation du mot de passe
- Ajouter des tests unitaires et instrumentés au-delà des exemples générés

## Auteur

**Saad Essfali** - [github.com/SaadEssfali](https://github.com/SaadEssfali)
