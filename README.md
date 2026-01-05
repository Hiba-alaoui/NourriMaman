# NourriMaman (MamaNourish)

**NourriMaman** est une application mobile complète dédiée à l'accompagnement nutritionnel des mamans (grossesse et allaitement). Elle permet de suivre son alimentation, de vérifier la compatibilité des aliments, et de gérer son profil nutritionnel en toute simplicité.

## 📱 Aperçu du Projet

Ce projet vise à fournir un outil fiable et ergonomique pour aider les futures et jeunes mamans à adopter une alimentation saine et adaptée à leurs besoins spécifiques.

### Fonctionnalités Principales

-   **Authentification Sécurisée** : Inscription et connexion par email/mot de passe.
-   **Recommandations Alimentaires** : Liste d'aliments classés par catégories (Recommandé, À éviter, Avec modération, Halal, etc.).
-   **Détails Nutritionnels** : Fiches détaillées pour chaque aliment (valeurs nutritionnelles, bienfaits, alternatives, risques).
-   **Suivi des Repas** : Journal de bord pour enregistrer ses repas et suivre son historique.
-   **Gestion de Profil** : Espace personnel avec statistiques de repas et informations sur le bébé (ex: âge).

---

## Interface et Écrans

Voici un aperçu des différentes interfaces de l'application **NourriMaman**, illustrant le parcours utilisateur complet.

### 1. Personnalisation (Onboarding)

Avant même de commencer, l'application s'adapte à la maman.
Une interface dédiée permet de renseigner :
-   **Préférences Alimentaires** : Végétarien, Halal, Bio, etc.
-   **Allergies** : Sélection d'allergènes à exclure.
-   **Stade de Grossesse** : Un curseur interactif permet d'indiquer le mois de grossesse (1er au 9ème mois) pour ajuster les recommandations.

### 2. Authentification

L'accès à l'application est sécurisé. Les utilisatrices peuvent créer un compte ou se connecter pour retrouver leurs données.

#### Inscription
Création de compte simple avec nom, email, téléphone et mot de passe.
![Page d'Inscription](android/screenshots/register.png)

#### Connexion
Accès rapide au compte existant.
![Page de Connexion](android/screenshots/login.png)

### 3. Guide Alimentaire

Le cœur de l'application : savoir quoi manger en toute sécurité.

#### Liste des Recommandations
Un code couleur clair (Vert = Recommandé, Rouge = À éviter, Orange = Modéré) permet d'identifier rapidement les aliments sûrs.
![Liste des Aliments](android/screenshots/recommendations.png)

#### Détails d'un Aliment
En cliquant sur un aliment (ex: Amandes), l'utilisatrice accède à une fiche complète :
-   **Statut** : Recommandé / À éviter.
-   **Valeurs Nutritionnelles** : Protéines, Fibres, Calories.
-   **Bienfaits** : Explications claires sur les apports (ex: "Excellente source de protéines végétales").
-   **Alternatives** : Suggestions d'aliments similaires.
![Détails Aliment](android/screenshots/food_detail.png)

### 4. Journal Alimentaire (Ajout de Repas)

Pour un suivi précis, l'utilisatrice peut ajouter ses repas via une interface complète :
-   **Type de Repas** : Petit-déjeuner, Déjeuner, Dîner, En-cas.
-   **Recherche d'Aliments** : Barre de recherche intuitive pour trouver des aliments dans la base de données.
-   **Horodatage** : Sélection de l'heure précise du repas.
-   **Notes** : Espace pour ajouter des commentaires personnels sur le repas.
-   **Quantités** : Ajustement des portions consommées.

En plus de l'ajout, l'application permet de consulter l'historique complet des repas enregistrés, classés par date et par type, avec un récapitulatif des calories.
![Journal des Repas](android/screenshots/meal_history.png)

### 5. Espace Personnel

Gestion des informations personnelles et suivi.

#### Profil Utilisateur
Cette page affiche :
-   Les informations du compte.
-   Des statistiques rapides (nombre de repas enregistrés).
-   Des informations contextuelles (ex: "Âge du bébé : 4 mois").
-   Un bouton de déconnexion.
![Profil Utilisateur](android/screenshots/profile.png)

---

## 🛠 Structure du Projet

Le projet est organisé en plusieurs modules :
-   `android/` : Code source de l'application mobile Android.
-   `backend/` : API et logique serveur (gestion des utilisateurs, base de données aliments).
-   `web/` : Interface web (administration ou landing page).

## Installation

*Instructions d'installation à compléter selon l'environnement technique (ex: cloner le repo, ouvrir avec Android Studio, lancer le serveur backend...)*
