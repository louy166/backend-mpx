# Documentation API Backend — Foncier Mauritanie (MPX)

> **Version de l'API :** `v1`  
> **Stack Backend :** Java 17 · Spring Boot · PostgreSQL 17 / PostGIS 3.5 · Spring Security JWT  
> **Destinataires :** Équipes Frontend (React Native & Angular) et Backend  
> **Prérequis Base de Données (PostgreSQL / PostGIS / Requêtes SQL) :** voir [DATABASE_SETUP.md](./DATABASE_SETUP.md)

---

## Sommaire

1. [Conventions Générales & Configuration](#1-conventions-générales--configuration)
2. [Flux d'Authentification OTP (Vue d'ensemble)](#2-flux-dauthentification-otp-vue-densemble)
3. [Endpoints d'Authentification (`/v1/auth`)](#3-endpoints-dauthentification-v1auth)
   - [3.1 Demander un code OTP (`POST /v1/auth/request-otp`)](#31-demander-un-code-otp)
   - [3.2 Vérifier le code OTP & Se connecter (`POST /v1/auth/verify-otp`)](#32-vérifier-le-code-otp--se-connecter)
   - [3.3 Rafraîchir la session (`POST /v1/auth/refresh`)](#33-rafraîchir-la-session-rotation-du-refresh-token)
   - [3.4 Fermer la session (`POST /v1/auth/logout`)](#34-fermer-la-session)
4. [Endpoints Utilisateurs, Profils, Rôles & KYC (`/v1/users/me`)](#4-endpoints-utilisateurs-profils-rôles--kyc-v1usersme)
   - [4.1 Récupérer mon profil (`GET /v1/users/me`)](#41-récupérer-mon-profil)
   - [4.2 Mettre à jour mon profil (`PUT /v1/users/me`)](#42-mettre-à-jour-mon-profil)
   - [4.3 Téléverser ma photo de profil (`POST /v1/users/me/photo`)](#43-téléverser-ma-photo-de-profil)
   - [4.4 Changer de rôle (`PUT /v1/users/me/role`)](#44-changer-de-rôle)
   - [4.5 Soumettre les documents KYC (`POST /v1/users/me/kyc`)](#45-soumettre-les-documents-kyc)
   - [4.6 Consulter mon statut KYC (`GET /v1/users/me/kyc-status`)](#46-consulter-mon-statut-kyc)
   - [4.7 Enregistrer un token push FCM/APNs (`PUT /v1/users/me/device`)](#47-enregistrer-un-token-push-fcmapns)
5. [Endpoints Biens Immobiliers, Recherche PostGIS & Favoris (`/v1/properties` & `/v1/users/me`)](#5-endpoints-biens-immobiliers-recherche-postgis--favoris-v1properties--v1usersme)
   - [5.1 Catalogue public & recherche multicritère (`GET /v1/properties`)](#51-catalogue-public--recherche-multicritère)
   - [5.2 Biens en vedette (`GET /v1/properties/featured`)](#52-biens-en-vedette)
   - [5.3 Biens à proximité GPS PostGIS (`GET /v1/properties/nearby`)](#53-biens-à-proximité-gps-postgis)
   - [5.4 Détail complet d'un bien (`GET /v1/properties/:id`)](#54-détail-complet-dun-bien)
   - [5.5 Créer un bien (`POST /v1/properties`)](#55-créer-un-bien)
   - [5.6 Modifier un bien (`PUT /v1/properties/:id`)](#56-modifier-un-bien)
   - [5.7 Téléverser des photos de bien (`POST /v1/properties/:id/photos`)](#57-téléverser-des-photos-de-bien)
   - [5.8 Modérer / Publier le statut d'un bien (`PATCH /v1/properties/:id/status`)](#58-modérer--publier-le-statut-dun-bien)
   - [5.9 Lister mes biens (`GET /v1/users/me/properties`)](#59-lister-mes-biens)
   - [5.10 Gérer mes favoris (`POST`, `DELETE`, `GET /v1/users/me/favorites`)](#510-gérer-mes-favoris)
   - [5.11 Gérer mes groupes de favoris (`/v1/users/me/favorite-groups`)](#511-gérer-mes-groupes-de-favoris)
   - [5.12 Téléverser un document foncier (`POST /v1/properties/:id/documents`)](#512-téléverser-un-document-foncier)
6. [Endpoints Déverrouillages des Coordonnées (`/v1/properties/:id/unlock` & `/v1/users/me/unlocks`)](#6-endpoints-déverrouillages-des-coordonnées)
   - [6.1 Déverrouiller les coordonnées d'un bien (`POST /v1/properties/:id/unlock`)](#61-déverrouiller-les-coordonnées-dun-bien)
   - [6.2 Historique de mes déverrouillages (`GET /v1/users/me/unlocks`)](#62-historique-de-mes-déverrouillages)
7. [Endpoints Notifications In-App (`/v1/notifications`)](#7-endpoints-notifications-in-app-notifications)
   - [7.1 Lister mes notifications (`GET /v1/notifications`)](#71-lister-mes-notifications)
   - [7.2 Marquer une notification comme lue (`PATCH /v1/notifications/:id/read`)](#72-marquer-une-notification-comme-lue)
   - [7.3 Tout marquer comme lu (`POST /v1/notifications/read-all`)](#73-tout-marquer-comme-lu)
8. [Endpoints Abonnements, Plans & Factures (`/v1/plans`, `/v1/subscriptions` & `/v1/users/me`)](#8-endpoints-abonnements-plans--factures)
   - [8.1 Liste publique des plans (`GET /v1/plans`)](#81-liste-publique-des-plans)
   - [8.2 Souscrire à un plan (`POST /v1/subscriptions`)](#82-souscrire-à-un-plan)
   - [8.3 Consulter mon abonnement actif (`GET /v1/users/me/subscription`)](#83-consulter-mon-abonnement-actif)
   - [8.4 Historique de mes factures (`GET /v1/users/me/invoices`)](#84-historique-de-mes-factures)
9. [Endpoints Mandats Immobiliers (`/v1/mandats`)](#9-endpoints-mandats-immobiliers-mandats)
   - [9.1 Lister mes mandats (`GET /v1/mandats`)](#91-lister-mes-mandats)
   - [9.2 Créer un mandat (`POST /v1/mandats`)](#92-créer-un-mandat)
   - [9.3 Modifier le statut d'un mandat (`PATCH /v1/mandats/:id/status`)](#93-modifier-le-statut-dun-mandat)
10. [Endpoints Opérations & Missions Terrain (`/v1/missions`)](#10-endpoints-opérations--missions-terrain-missions)
    - [10.1 Lister les missions (`GET /v1/missions`)](#101-lister-les-missions)
    - [10.2 Assigner une mission terrain (`POST /v1/missions`)](#102-assigner-une-mission-terrain-back-office)
    - [10.3 Détail d'une mission & bien associé (`GET /v1/missions/:id`)](#103-détail-dune-mission--bien-associé)
    - [10.4 Exécuter / Clôturer une mission (`PATCH /v1/missions/:id`)](#104-exécuter--clôturer-une-mission)
    - [10.5 Téléverser les photos de vérification (`POST /v1/missions/:id/photos`)](#105-téléverser-les-photos-de-vérification)
11. [Référentiels Publics (`/v1/cities` & `/v1/property-types`)](#11-référentiels-publics-v1cities--v1property-types)
12. [Endpoints Back-Office Administrateur (`/v1/admin/**`)](#12-endpoints-back-office-administrateur-v1admin)
    - [12.1 Gestion des Utilisateurs & Comptes de test (`/v1/admin/users`)](#121-gestion-des-utilisateurs--comptes-de-test)
    - [12.2 Annonces & Statistiques Dashboard (`/v1/admin/properties`, `/v1/admin/dashboard/stats`)](#122-annonces--statistiques-dashboard)
    - [12.3 Types de Biens (`/v1/admin/property-types`)](#123-types-de-biens)
    - [12.4 Villes FR/AR (`/v1/admin/cities`)](#124-villes-frar)
    - [12.5 Modération KYC (`/v1/admin/kyc`)](#125-modération-kyc)
    - [12.6 Agents de Terrain & Négociateurs (`/v1/admin/agents`)](#126-agents-de-terrain--négociateurs)
    - [12.7 Rôles & Permissions (`/v1/admin/roles`)](#127-rôles--permissions)
    - [12.8 Titres Fonciers (`/v1/admin/titres-fonciers`)](#128-titres-fonciers)
13. [Documentation Interactive OpenAPI / Swagger UI (`/api/docs`)](#13-documentation-interactive-openapi--swagger-ui-apidocs)
14. [Structure des Tokens JWT, Objet `User` & Enums](#14-structure-des-tokens-jwt-objet-user--enums)
15. [Format Standardisé des Erreurs & Localisation (`fr` / `ar`)](#15-format-standardisé-des-erreurs--localisation-fr--ar)
16. [Enveloppe de Pagination & Coordonnées GPS](#16-enveloppe-de-pagination--coordonnées-gps)

---

## 1. Conventions Générales & Configuration

### URLs de base & Préfixe `/v1`
| Environnement | Base URL |
| :--- | :--- |
| **Développement local** | `http://localhost:8080/v1` *(Swagger UI : `http://localhost:8080/api/docs`)* |
| **Production** | `https://api.fonciermauritanie.mr/v1` |

> **Double mapping `/v1/...` et `/...` :** Tous les endpoints REST sont exposés simultanément sous `/v1/...` (préfixe recommandé pour Mobile & Back-Office) **et** à la racine `/...` pour rétrocompatibilité (ou lorsque le reverse proxy réécrit le préfixe `/v1`).  
> **Attention dans Postman / Insomnia :** Veillez à ne pas laisser d'espace à la fin de l'URL (ex. `%20`).

### En-têtes HTTP (Headers)
| Header | Valeur | Obligatoire | Description |
| :--- | :--- | :---: | :--- |
| `Content-Type` | `application/json` | Oui | Pour toutes les requêtes avec un corps JSON (`multipart/form-data` pour les fichiers) |
| `Authorization` | `Bearer <access_token>` | Routes protégées | Jeton JWT d'accès (durée de vie : **1 heure**) |
| `Accept-Language` | `fr` ou `ar` | Optionnel | Défaut : `fr`. Permet d'obtenir les messages d'erreur traduits en français ou en arabe |

### Règles de formatage JSON
* **Casse des propriétés :** Tous les champs JSON en entrée et en sortie utilisent strictement le format **`snake_case`**.
* **Dates & Horodatages :** Format **ISO 8601 UTC** (`2026-10-23T21:00:00Z`).
* **Identifiants :** Tous les identifiants sont des **UUID v4** (`"550e8400-e29b-41d4-a716-446655440000"`).

---

## 2. Flux d'Authentification OTP (Vue d'ensemble)

L'authentification s'effectue **sans mot de passe** en 2 étapes par **OTP SMS ou Email**. Si le numéro de téléphone ou l'adresse email n'est pas encore enregistré, **le compte utilisateur est créé automatiquement** lors de la validation du premier code OTP avec le rôle `particulier` et l'abonnement `gratuit` (`telephone` est nullable pour les comptes créés uniquement par email).

```mermaid
sequenceDiagram
    autonumber
    participant App as Client HTTP
    participant API as Backend API (/v1/auth)
    participant DB as PostgreSQL

    App->>API: POST /v1/auth/request-otp { "telephone": "+22237123456" } ou { "email": "user@example.com" }
    API-->>App: 200 OK { "message": "OTP envoyé", "expires_in": 300 }
    
    Note over App,API: En environnement de dev : le code OTP est affiché dans la console backend<br/>et le code fixe "123456" est accepté.

    App->>API: POST /v1/auth/verify-otp { "telephone" | "email", "otp": "123456" }
    API->>DB: Recherche ou auto-création de l'utilisateur
    API-->>App: 200 OK { "access_token", "refresh_token", "user": { ... } }

    Note over App,API: Lorsque l'access_token expire (401 UNAUTHORIZED) :
    App->>API: POST /v1/auth/refresh { "refresh_token": "<ancien_refresh_token>" }
    API-->>App: 200 OK { "access_token": "<nouveau>", "refresh_token": "<nouveau>" }
```

---

## 3. Endpoints d'Authentification (`/v1/auth`)

### 3.1 Demander un code OTP

Génère et envoie un code OTP à 6 chiffres valable **5 minutes (300 secondes)** par **SMS** ou **Email**.

* **Méthode & URL :** `POST /v1/auth/request-otp` *(alias `POST /auth/request-otp`)*
* **Accès :** Public
* **Rate Limiting :** Maximum **3 demandes par minute** et par identifiant (numéro de téléphone ou adresse email). Au-delà, l'API retourne `429 Too Many Requests` avec le header `Retry-After` (en secondes).

#### Corps de la requête (Request Body)
```json
{
  "telephone": "+22237123456"
}
```
*Ou par adresse email :*
```json
{
  "email": "user@example.com"
}
```
> **Contraintes :**
> * **Au moins un des deux champs** (`telephone` ou `email`) est obligatoire (`400 VALIDATION_ERROR` sinon).
> * Si `telephone` est fourni, il doit respecter le format mauritanien `^\+222\d{8}$`.
> * Si `email` est fourni, il doit être une adresse email valide.

#### Réponse `200 OK`
```json
{
  "message": "OTP envoyé",
  "expires_in": 300
}
```

#### Exemple d'appel (`cURL`)
```bash
curl -X POST http://localhost:8080/v1/auth/request-otp \
  -H "Content-Type: application/json" \
  -H "Accept-Language: fr" \
  -d '{"email": "user@example.com"}'
```

---

### 3.2 Vérifier le code OTP & Se connecter

Vérifie le code OTP à 6 chiffres (SMS ou Email), crée automatiquement l'utilisateur s'il s'agit de sa première connexion, et retourne le couple de jetons JWT ainsi que le profil utilisateur complet.

* **Méthode & URL :** `POST /v1/auth/verify-otp` *(alias `POST /auth/verify-otp`)*
* **Accès :** Public

#### Mode Développement (`dev`)
1. Le code aléatoire généré lors de `/request-otp` est affiché dans les logs du serveur :
   `[OTP SMS SIMULATION] Téléphone: +22237123456 | Code généré: 849201 (ou code dev: 123456)`  
   `[OTP EMAIL SIMULATION] Email: user@example.com | Code généré: 849201 (ou code dev: 123456)`
2. Le code de test universel **`123456`** est également accepté en local.

#### Corps de la requête (Request Body)
```json
{
  "telephone": "+22237123456",
  "otp": "123456"
}
```
*Ou par email :*
```json
{
  "email": "user@example.com",
  "otp": "123456"
}
```

#### Réponse `200 OK`
```json
{
  "access_token": "eyJhbGciOiJIUzM4NCJ9...",
  "refresh_token": "eyJhbGciOiJIUzM4NCJ9...",
  "user": {
    "id": "918429d3-3966-4846-a1a7-baa9a5375b96",
    "telephone": "+22237123456",
    "nom": null,
    "prenom": null,
    "email": null,
    "role": "particulier",
    "role_id": "a1b2c3d4-0000-4000-8000-000000000001",
    "permissions": ["view_properties", "manage_favorites"],
    "photo_url": null,
    "nni": null,
    "kyc_verifie": false,
    "statut_kyc": "non_verifie",
    "est_actif": true,
    "date_inscription": "2026-12-07T11:19:10.809200Z",
    "derniere_connexion": "2026-12-07T11:19:10.825100Z",
    "plan": "gratuit",
    "langue": "fr"
  }
}
```

---

### 3.3 Rafraîchir la session (Rotation du Refresh Token)

Permet d'obtenir un nouvel `access_token` (1h) et un nouveau `refresh_token` (30j) sans redemander de code SMS à l'utilisateur.

* **Méthode & URL :** `POST /auth/refresh`
* **Accès :** Public (authentifié par le `refresh_token` fourni dans le corps)
* **Règle de sécurité importante (Rotation stricte) :** Chaque `refresh_token` est à **usage unique**. Dès qu'il est utilisé sur `/auth/refresh`, il est immédiatement invalidé et remplacé par le nouveau `refresh_token` retourné dans la réponse.

#### Corps de la requête (Request Body)
```json
{
  "refresh_token": "eyJhbGciOiJIUzM4NCJ9..."
}
```

#### Réponse `200 OK`
```json
{
  "access_token": "eyJhbGciOiJIUzM4NCJ9.newAccess...",
  "refresh_token": "eyJhbGciOiJIUzM4NCJ9.newRefresh..."
}
```

---

### 3.4 Fermer la session

Révoque immédiatement le `refresh_token` côté serveur.

* **Méthode & URL :** `POST /auth/logout`
* **Accès :** Public / Authentifié

#### Corps de la requête (Request Body)
```json
{
  "refresh_token": "eyJhbGciOiJIUzM4NCJ9..."
}
```

#### Réponse `200 OK`
```json
{
  "message": "Session fermée"
}
```

---

## 4. Endpoints Utilisateurs, Profils, Rôles & KYC (`/users/me`)

> **Authentification requise :** Tous les endpoints ci-dessous exigent le header `Authorization: Bearer <access_token>`.

### 4.1 Récupérer mon profil
* **Méthode & URL :** `GET /users/me`
* **Accès :** Authentifié (`Bearer <access_token>`)

```bash
curl -X GET http://localhost:8080/users/me \
  -H "Authorization: Bearer <access_token>"
```

---

### 4.2 Mettre à jour mon profil
* **Méthode & URL :** `PUT /users/me`
* **Accès :** Authentifié (`Bearer <access_token>`)

```json
{
  "nom": "Diallo",
  "prenom": "Aminata",
  "email": "aminata@mail.mr",
  "langue": "ar"
}
```

---

### 4.3 Téléverser ma photo de profil
* **Méthode & URL :** `POST /users/me/photo`
* **Content-Type :** `multipart/form-data` (champ `photo`, `image/jpeg`, `image/png` ou `image/webp`, max **10 Mo**)

```bash
curl -X POST http://localhost:8080/users/me/photo \
  -H "Authorization: Bearer <access_token>" \
  -F "photo=@/chemin/vers/avatar.jpg"
```

---

### 4.4 Changer de rôle
* **Méthode & URL :** `PUT /v1/users/me/role` *(alias `PUT /users/me/role`)*
* **Rôles autorisés en self-service :** `particulier`, `proprietaire`, `apporteur`, `verificateur`, `gestionnaire_locatif`
* **Sécurité :** Toute tentative d'envoyer `admin`, `super_admin`, `administrateur`, `agent_terrain` ou `negociateur` retourne **`403 FORBIDDEN`** (les rôles admin et agents sont gérés exclusivement dans le back-office administrateur).

```json
{
  "role": "proprietaire"
}
```

---

### 4.5 Soumettre les documents KYC
* **Méthode & URL :** `POST /v1/users/me/kyc` *(alias `POST /users/me/kyc`)*
* **Content-Type :** `multipart/form-data` (`nni` à 10 chiffres + fichiers `recto`, `verso`, `selfie`)
* **Comportement :** Enregistre les 3 documents avec empreinte `SHA-256`, passe `statut_kyc` à `en_attente`, renseigne `date_soumission` et réinitialise `motif_refus`.

```bash
curl -X POST http://localhost:8080/v1/users/me/kyc \
  -H "Authorization: Bearer <access_token>" \
  -F "nni=1234567890" \
  -F "recto=@/chemin/vers/cni_recto.jpg" \
  -F "verso=@/chemin/vers/cni_verso.jpg" \
  -F "selfie=@/chemin/vers/selfie.jpg"
```

---

### 4.6 Consulter mon statut KYC
* **Méthode & URL :** `GET /v1/users/me/kyc-status` *(alias `GET /users/me/kyc-status`)*
* **Accès :** Authentifié (`Bearer <access_token>`)
* **Statuts possibles :** `non_verifie`, `en_attente`, `approuve`, `refuse`

#### Réponse `200 OK`
```json
{
  "statut": "en_attente",
  "date_soumission": "2026-12-07T10:15:00Z",
  "motif_refus": null
}
```

---

### 4.7 Enregistrer un token push FCM/APNs
* **Méthode & URL :** `PUT /v1/users/me/device` *(alias `PUT /users/me/device`)*

```json
{
  "device_token": "fcm-token-xyz-123456"
}
```

---

## 5. Endpoints Biens Immobiliers, Recherche PostGIS & Favoris (`/properties` & `/users/me`)

> **Jeu de données de démonstration (Seed) :** Au démarrage en environnement de développement (`app.seed.enabled=true`), si aucun bien publié n'est présent, le serveur génère automatiquement **10 biens immobiliers réalistes** (Nouakchott & Nouadhibou) avec coordonnées PostGIS et photos.

### 5.1 Catalogue public & recherche multicritère

Retourne la liste paginée des biens au statut `publie`. Si un header `Authorization: Bearer <access_token>` est fourni, le booléen `est_favori` est calculé pour l'utilisateur connecté.

* **Méthode & URL :** `GET /properties`
* **Accès :** Public (JWT optionnel)

#### Paramètres de requête (Query Params)
| Paramètre | Type | Défaut | Description |
| :--- | :--- | :---: | :--- |
| `type` | `string` | — | Code ou nom FR d'un type de bien actif géré en back-office (`terrain`, `maison`, `appartement`, `bureau`, `commercial`, `villa`, `immeuble`, `ferme`, `entrepot`, `autre`, ou types personnalisés) |
| `transaction` | `string` | — | `vente`, `location`, `colocation` |
| `ville` | `string` | — | Filtre exact insensible à la casse (ex. `Nouakchott`, `Nouadhibou`) |
| `prix_min` | `number` | — | Prix minimum en MRU |
| `prix_max` | `number` | — | Prix maximum en MRU |
| `surface_min` | `number` | — | Surface minimale en m² |
| `chambres_min` | `integer` | — | Nombre minimal de chambres |
| `est_bati` | `boolean` | — | Filtre terrain bâti (`true`) ou non bâti (`false`) |
| `titre_foncier` | `string` | — | Filtre partiel insensible à la casse sur la référence du titre foncier (ex. `TF-12345`) |
| `lat` & `lng` | `number` | — | Coordonnées GPS centre pour recherche radiale PostGIS (`ST_DWithin`) |
| `rayon_km` | `number` | `10` | Rayon de recherche en kilomètres autour de `(lat, lng)` |
| `tri` | `string` | `recent` | `recent`, `prix_asc`, `prix_desc`, `populaire` |
| `q` | `string` | — | Recherche plein texte sur titre, description, quartier, ville, référence |
| `page` | `integer` | `1` | Numéro de page (>= 1) |
| `per_page` | `integer` | `20` | Éléments par page (max `100`) |

> **Traduction arabe (`ville_ar`) :** Chaque objet retourné dans `PropertySummaryDto` et `PropertyDetailDto` inclut automatiquement `"ville_ar"` (ex. `"نواكشوط"`) résolu depuis le référentiel des villes.

#### Exemple d'appel (`cURL`)
```bash
curl -X GET "http://localhost:8080/properties?type=maison&transaction=vente&ville=Nouakchott&tri=prix_asc&page=1&per_page=20"
```

---

### 5.2 Biens en vedette

Retourne les biens publiés disposant du badge `est_vip = true` ou `est_verifie = true`, triés par priorité VIP puis popularité.

* **Méthode & URL :** `GET /properties/featured`
* **Accès :** Public (JWT optionnel)

```bash
curl -X GET "http://localhost:8080/properties/featured?page=1&per_page=10"
```

---

### 5.3 Biens à proximité GPS PostGIS

Recherche géospatiale indexée (`GIST` sur `geography(Point, 4326)`) autour d'une position GPS, triée par distance réelle croissante (`distance_km`).

* **Méthode & URL :** `GET /properties/nearby?lat=18.0900&lng=-15.9700&rayon_km=5`
* **Accès :** Public (JWT optionnel)
* **Paramètres obligatoires :** `lat` (`-90..90`) et `lng` (`-180..180`)
* **Paramètres optionnels :** `rayon_km` (défaut `10`), `type`, `transaction`, `page`, `per_page`

```bash
curl -X GET "http://localhost:8080/properties/nearby?lat=18.0900&lng=-15.9700&rayon_km=5"
```

---

### 5.4 Détail complet d'un bien

Retourne le détail complet d'un bien, incluant l'objet `proprietaire` (sans exposer son numéro de téléphone ni son email avant déverrouillage), la liste `documents`, le compteur `nombre_vues` (**incrémenté automatiquement à chaque appel**) et `est_favori`.

* **Méthode & URL :** `GET /properties/:id`
* **Accès :** Public pour les biens `publie` ; réservé au propriétaire / rôles internes pour les biens en `brouillon` ou `soumis`.
* **Protection GPS anti-contournement :** La coordonnée `localisation` et l'`adresse` retournées sont floutées (`position_floue` dans un rayon de ~300 m) tant que l'appelant n'est pas le propriétaire, un rôle interne habilité ou détenteur d'un déverrouillage de niveau `N3`.

#### Réponse `200 OK`
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "reference": "FM-2026-00001",
  "titre": "Villa moderne R+1 avec piscine à Tevragh Zeina",
  "description": "Magnifique villa titrée de 5 chambres...",
  "description_ar": "فيلا حديثة مع مسبح وحديقة في تفرغ زينة",
  "type": "maison",
  "type_nom_fr": "Maison",
  "type_nom_ar": "منزل",
  "status": "publie",
  "transaction": "vente",
  "prix": 38000000.00,
  "devise": "MRU",
  "surface_m2": 480.00,
  "nombre_pieces": 7,
  "nombre_chambres": 5,
  "nombre_salles_bain": 4,
  "est_bati": true,
  "rues_adjacentes": ["Rue Ahmed Ould Mohamed", "Avenue Gamal"],
  "nombre_etages": 1,
  "titre_foncier": "TF-12345-NKC",
  "type_titre": "titre_foncier",
  "adresse": "Tevragh Zeina",
  "ville": "Nouakchott",
  "ville_ar": "نواكشوط",
  "quartier": "Tevragh Zeina",
  "localisation": {
    "latitude": 18.0998,
    "longitude": -15.9765
  },
  "photos": [
    "https://images.unsplash.com/photo-1613490493576-7fde63acd811?w=800"
  ],
  "proprietaire_id": "918429d3-3966-4846-a1a7-baa9a5375b96",
  "proprietaire": {
    "id": "918429d3-3966-4846-a1a7-baa9a5375b96",
    "nom": "Mint Abdallahi",
    "prenom": "Mariem",
    "photo_url": null
  },
  "documents": [],
  "est_verifie": true,
  "est_vip": true,
  "nombre_vues": 14,
  "est_favori": false,
  "date_creation": "2026-10-27T21:55:00Z",
  "date_modification": "2026-10-27T21:55:00Z"
}
```

---

### 5.5 Créer un bien

Crée une nouvelle annonce immobilière (`brouillon` par défaut, ou `soumis`), génère automatiquement sa référence unique `FM-AAAA-NNNNN`, résout automatiquement `ville_ar` et calcule sa coordonnée floutée PostGIS.

* **Méthode & URL :** `POST /v1/properties` *(alias `POST /properties`)*
* **Accès :** Authentifié (`Bearer <access_token>`)
* **Blocage KYC obligatoire :** Retourne **`403 FORBIDDEN`** si l'utilisateur connecté a `kyc_verifie == false` *(les rôles `admin` / `super_admin` sont exemptés)*.

#### Corps de la requête (Request Body)
```json
{
  "titre": "Terrain angle Tevragh Zeina",
  "description": "Parcelle viabilisée proche des axes principaux",
  "type": "terrain",
  "transaction": "vente",
  "prix": 25000000,
  "surface_m2": 600,
  "est_bati": false,
  "rues_adjacentes": ["Rue Ahmed Ould Mohamed", "Avenue Gamal"],
  "nombre_etages": 0,
  "titre_foncier": "TF-12345-NKC",
  "type_titre": "titre_foncier",
  "adresse": "Ilot K, Tevragh Zeina",
  "ville": "Nouakchott",
  "quartier": "Tevragh Zeina",
  "localisation": {
    "latitude": 18.09,
    "longitude": -15.97
  },
  "status": "brouillon"
}
```
> **Valeurs `type_titre` acceptées :** `titre_foncier`, `permis_occuper`, `concession`, `autre`.

#### Réponse `201 Created`
Retourne l'objet `PropertyDetail` complet créé.

---

### 5.6 Modifier un bien

Met à jour partiellement un bien existant (y compris `est_bati`, `rues_adjacentes`, `nombre_etages`, `titre_foncier`, `type_titre`, et résolution automatique de `ville_ar` si `ville` change). Seul le propriétaire du bien (ou un administrateur) est autorisé à effectuer cette opération (`403 FORBIDDEN` sinon).

* **Méthode & URL :** `PUT /v1/properties/:id` *(alias `PUT /properties/:id`)*
* **Accès :** Authentifié — Propriétaire uniquement (`Bearer <access_token>`)

```bash
curl -X PUT http://localhost:8080/properties/<property_id> \
  -H "Authorization: Bearer <access_token>" \
  -H "Content-Type: application/json" \
  -d '{"prix": 24000000, "status": "soumis"}'
```

---

### 5.7 Téléverser des photos de bien

Téléverse une ou plusieurs photos pour un bien immobilier en `multipart/form-data`.

* **Méthode & URL :** `POST /properties/:id/photos`
* **Accès :** Authentifié — Propriétaire uniquement (`Bearer <access_token>`)
* **Content-Type :** `multipart/form-data`
* **Champ attendu :** `photos` (1 à N fichiers `image/jpeg`, `image/png` ou `image/webp`)
* **Limites :** Maximum **5 Mo par photo** (`413 FILE_TOO_LARGE` au-delà) et **15 photos maximum au total par bien** (`400 VALIDATION_ERROR` au-delà).

#### Réponse `201 Created`
```json
{
  "photos": [
    "http://localhost:8080/uploads/properties/550e8400.../photo-a1b2.jpg",
    "http://localhost:8080/uploads/properties/550e8400.../photo-c3d4.png"
  ]
}
```

#### Exemple d'appel (`cURL`)
```bash
curl -X POST http://localhost:8080/properties/<property_id>/photos \
  -H "Authorization: Bearer <access_token>" \
  -F "photos=@/chemin/vers/photo1.jpg" \
  -F "photos=@/chemin/vers/photo2.jpg"
```

---

### 5.8 Modérer / Publier le statut d'un bien

Permet à un `verificateur` ou `admin` de faire évoluer le statut d'un bien (`en_verification`, `verifie`, `publie`, `rejete`, `vendu`, `loue`).

* **Méthode & URL :** `PATCH /properties/:id/status`
* **Accès :** Authentifié — Rôles `verificateur` ou `admin` uniquement (`403 FORBIDDEN` sinon)

```json
{
  "status": "publie",
  "est_verifie": true,
  "est_vip": false
}
```
> **Règle métier :** Pour les statuts `vendu` ou `loue`, le champ `prix_conclu` (> 0) est obligatoire.

---

### 5.9 Lister mes biens

Retourne la liste paginée de tous les biens appartenant à l'utilisateur connecté, tous statuts confondus, avec filtre optionnel `?status=`.

* **Méthode & URL :** `GET /users/me/properties?status=brouillon&page=1&per_page=20`
* **Accès :** Authentifié (`Bearer <access_token>`)

```bash
curl -X GET "http://localhost:8080/users/me/properties?status=brouillon" \
  -H "Authorization: Bearer <access_token>"
```

---

### 5.10 Gérer mes favoris

* **Ajouter aux favoris :** `POST /v1/users/me/favorites/:propertyId` (idempotent)
  ```json
  { "message": "Ajouté aux favoris", "est_favori": true }
  ```
* **Retirer des favoris :** `DELETE /v1/users/me/favorites/:propertyId` (idempotent)
  ```json
  { "message": "Retiré des favoris", "est_favori": false }
  ```
* **Lister mes favoris (paginée) :** `GET /v1/users/me/favorites?page=1&per_page=20` -> retourne une `PageResponse<Property>` où chaque bien a `"est_favori": true`.

---

### 5.11 Gérer mes groupes de favoris

Permet à l'utilisateur authentifié d'organiser ses favoris par dossiers personnalisés.

| Méthode & URL | Description | Corps / Réponse |
| :--- | :--- | :--- |
| `GET /v1/users/me/favorite-groups` | Liste mes groupes de favoris | `200 OK` — Tableau de `FavoriteGroup` |
| `POST /v1/users/me/favorite-groups` | Créer un groupe | Body `{ "nom": "Terrains Tevragh Zeina" }` → `201 Created` |
| `PUT /v1/users/me/favorite-groups/:groupId` | Renommer un groupe | Body `{ "nom": "Nouveau nom" }` → `200 OK` |
| `DELETE /v1/users/me/favorite-groups/:groupId` | Supprimer un groupe | `200 OK` `{ "message": "Groupe de favoris supprimé" }` |
| `POST /v1/users/me/favorite-groups/:groupId/properties/:propertyId` | Ajouter un bien au groupe *(l'ajoute aussi aux favoris si absent)* | `200 OK` — Objet `FavoriteGroup` mis à jour |
| `DELETE /v1/users/me/favorite-groups/:groupId/properties/:propertyId` | Retirer un bien du groupe | `200 OK` — Objet `FavoriteGroup` mis à jour |

#### Exemple de réponse (`GET /v1/users/me/favorite-groups`)
```json
[
  {
    "id": "d290f1ee-6c54-4b01-90e6-d701748f0851",
    "nom": "Terrains Tevragh Zeina",
    "nombre_biens": 5,
    "date_creation": "2026-12-01T00:00:00Z"
  }
]
```

---

### 5.12 Téléverser un document foncier

Permet au propriétaire d'un bien (ou à un `admin`) de déposer un justificatif juridique ou technique scellé par empreinte `SHA-256`.

* **Méthode & URL :** `POST /properties/:id/documents`
* **Accès :** Authentifié — Propriétaire du bien ou `admin` (`403 FORBIDDEN` sinon)
* **Content-Type :** `multipart/form-data`
* **Champs attendus :**
  * `type` *(obligatoire)* : `titre_foncier`, `acte_vente`, `permis_construire`, `photo`, `plan`, ou `autre`
  * `file` *(obligatoire)* : fichier PDF, JPEG, PNG ou WebP (**10 Mo maximum** — `413 FILE_TOO_LARGE` au-delà)

```bash
curl -X POST "http://localhost:8080/properties/<bien_id>/documents" \
  -H "Authorization: Bearer <access_token>" \
  -F "type=titre_foncier" \
  -F "file=@titre_foncier.pdf"
```

#### Réponse `201 Created`
```json
{
  "id": "b7a12f10-81c9-4e1a-91d4-22449f1a09bc",
  "bien_id": "550e8400-e29b-41d4-a716-446655440000",
  "type": "titre_foncier",
  "nom_fichier": "titre_foncier.pdf",
  "url": "http://localhost:8080/uploads/properties/550e8400-e29b-41d4-a716-446655440000/documents/titre_foncier-uuid.pdf",
  "taille_octets": 245000,
  "date_upload": "2026-10-30T20:30:00Z",
  "verifie": false
}
```
> **Confidentialité (`GET /properties/:id`) :** Pour les pièces juridiques restreintes (`titre_foncier`, `acte_vente`, `permis_construire`, `autre`), `url` vaut `null` tant que le visiteur n'a pas déverrouillé le bien (`POST /properties/:id/unlock`), tandis que `type`, `nom_fichier` et `verifie` restent affichés.

---

## 6. Endpoints Déverrouillages des Coordonnées

### 6.1 Déverrouiller les coordonnées d'un bien

Dévoile le téléphone et l'email du propriétaire d'un bien publié, lève le floutage GPS (`N3`) sur `GET /properties/:id`, et notifie le propriétaire in-app.

* **Méthode & URL :** `POST /properties/:id/unlock`
* **Accès :** Authentifié (`Bearer <access_token>`)
* **Règles tarifaires & Idempotence :**
  1. Si le bien a **déjà été déverrouillé** par cet utilisateur (ou s'il en est le propriétaire) : appel idempotent gratuit (`"prix_paye": 0`).
  2. Si l'utilisateur dispose d'un **abonnement actif** avec quota disponible (`deverrouillages_inclus = -1` ou `deverrouillages_utilises < deverrouillages_inclus`) : consomme 1 unité du quota (`"prix_paye": 0`).
  3. Sinon : facturation unitaire à l'acte (**`500` MRU** par défaut) avec génération automatique d'une facture `FAC-AAAA-NNNNN`.

```bash
curl -X POST "http://localhost:8080/properties/<bien_id>/unlock" \
  -H "Authorization: Bearer <access_token>"
```

#### Réponse `200 OK`
```json
{
  "telephone_proprietaire": "+22237000000",
  "email_proprietaire": "proprio@mail.mr",
  "prix_paye": 500
}
```

---

### 6.2 Historique de mes déverrouillages

* **Méthode & URL :** `GET /users/me/unlocks?page=1&per_page=20`
* **Accès :** Authentifié (`Bearer <access_token>`)

#### Réponse `200 OK`
```json
{
  "data": [
    {
      "id": "e1d2c3b4-0000-4000-8000-000000000001",
      "bien_id": "550e8400-e29b-41d4-a716-446655440000",
      "bien_titre": "Villa moderne R+1 avec piscine à Tevragh Zeina",
      "bien_ville": "Nouakchott",
      "bien_quartier": "Tevragh Zeina",
      "telephone_proprietaire": "+22237000000",
      "email_proprietaire": "proprio@mail.mr",
      "prix_paye": 500,
      "date_deverrouillage": "2026-10-30T20:32:00Z"
    }
  ],
  "total": 1,
  "page": 1,
  "per_page": 20,
  "total_pages": 1
}
```

---

## 7. Endpoints Notifications In-App (`/notifications`)

### 7.1 Lister mes notifications

* **Méthode & URL :** `GET /notifications?lu=false&page=1&per_page=20`
* **Accès :** Authentifié (`Bearer <access_token>`)
* **Paramètres optionnels :** `lu` (`true` ou `false`), `page` (défaut `1`), `per_page` (défaut `20`).

```json
{
  "data": [
    {
      "id": "7f9a8b12-1111-4222-9333-444455556666",
      "titre": "Coordonnées déverrouillées",
      "message": "Un acheteur intéressé a déverrouillé les coordonnées de votre bien « Villa moderne R+1 ».",
      "type": "deverrouillage",
      "lu": false,
      "lu_le": null,
      "metadata": {
        "bien_id": "550e8400-e29b-41d4-a716-446655440000",
        "bien_reference": "FM-2026-00001"
      },
      "date_creation": "2026-10-30T20:32:00Z"
    }
  ],
  "total": 1,
  "page": 1,
  "per_page": 20,
  "total_pages": 1
}
```

---

### 7.2 Marquer une notification comme lue

* **Méthode & URL :** `PATCH /notifications/:id/read`
* **Accès :** Authentifié — Destinataire de la notification uniquement (`404 NOT_FOUND` sinon)
* **Réponse `200 OK` :** Objet `Notification` mis à jour avec `"lu": true` et `"lu_le"` renseigné.

---

### 7.3 Tout marquer comme lu

* **Méthode & URL :** `POST /notifications/read-all`
* **Accès :** Authentifié (`Bearer <access_token>`)

```json
{
  "message": "Toutes les notifications ont été marquées comme lues",
  "updated_count": 3
}
```

---

## 8. Endpoints Abonnements, Plans & Factures

### 8.1 Liste publique des plans

* **Méthode & URL :** `GET /plans`
* **Accès :** Public (aucun token requis)
* **Note sur les quotas :** `-1` signifie **illimité**. Le plafond `limite_annonces` est contrôlé automatiquement lors de `POST /properties`.

```json
[
  { "id": "gratuit", "nom": "Gratuit", "prix": 0, "limite_annonces": 2, "deverrouillages_inclus": 0 },
  { "id": "basic", "nom": "Starter", "prix": 5000, "limite_annonces": 10, "deverrouillages_inclus": 5 },
  { "id": "premium", "nom": "Pro", "prix": 15000, "limite_annonces": 50, "deverrouillages_inclus": 30 },
  { "id": "vip", "nom": "VIP", "prix": 50000, "limite_annonces": -1, "deverrouillages_inclus": -1 }
]
```

---

### 8.2 Souscrire à un plan

Active immédiatement le plan choisi pour 12 mois (sans reconduction tacite automatique), met à jour `user.plan`, génère la facture correspondante (`FAC-AAAA-NNNNN`) et envoie une notification in-app.

* **Méthode & URL :** `POST /subscriptions`
* **Accès :** Authentifié (`Bearer <access_token>`)
* **Méthodes de paiement acceptées :** `mobile_money` (Sedad / Masrvi / Bankily — requiert `numero_paiement` au format `+222XXXXXXXX`) ou `carte_bancaire`.

```json
{
  "plan_id": "premium",
  "methode_paiement": "mobile_money",
  "numero_paiement": "+22237123456"
}
```

#### Réponse `201 Created`
```json
{
  "id": "a0b1c2d3-4444-4555-8666-777788889999",
  "plan_id": "premium",
  "plan_nom": "Pro",
  "statut": "actif",
  "prix": 15000,
  "limite_annonces": 50,
  "deverrouillages_inclus": 30,
  "deverrouillages_utilises": 0,
  "deverrouillages_restants": 30,
  "methode_paiement": "mobile_money",
  "numero_paiement": "+22237123456",
  "date_debut": "2026-10-30",
  "date_fin": "2027-10-30"
}
```

---

### 8.3 Consulter mon abonnement actif

* **Méthode & URL :** `GET /users/me/subscription`
* **Accès :** Authentifié (`Bearer <access_token>`)
* **Comportement :** Retourne l'abonnement actif courant (ou le résumé par défaut du plan `gratuit` si aucune souscription payante n'a encore été effectuée).

---

### 8.4 Historique de mes factures

Retourne l'historique paginé des factures d'abonnement et de déverrouillage à l'acte de l'utilisateur connecté.

* **Méthode & URL :** `GET /users/me/invoices?page=1&per_page=20`
* **Accès :** Authentifié (`Bearer <access_token>`)

```json
{
  "data": [
    {
      "id": "f9e8d7c6-1234-4567-89ab-cdef01234567",
      "reference": "FAC-2026-00001",
      "type": "abonnement",
      "montant": 15000,
      "devise": "MRU",
      "statut": "paye",
      "bien_id": null,
      "date_creation": "2026-10-30T20:35:00Z"
    }
  ],
  "total": 1,
  "page": 1,
  "per_page": 20,
  "total_pages": 1
}
```

---

## 9. Endpoints Mandats Immobiliers (`/mandats`)

### 9.1 Lister mes mandats
* **Méthode & URL :** `GET /mandats?status=actif&page=1&per_page=20`
* **Accès :** Authentifié (`Bearer <access_token>`)
* **Filtrage automatique selon le rôle :**
  * `proprietaire` / `particulier` : mandats dont l'utilisateur est le propriétaire.
  * `agent_terrain` / `negociateur` / `gestionnaire_locatif` / `apporteur` : mandats assignés à l'agent connecté.
  * `admin` / `verificateur` : l'ensemble des mandats de la plateforme.
* **Paramètre optionnel :** `status` (`actif`, `expire`, `resilie`, `suspendu`).

```json
{
  "data": [
    {
      "id": "b1a2c3d4-5678-49ab-9cde-f01234567890",
      "reference": "MAN-2026-00001",
      "bien_id": "11223344-5566-7788-99aa-bbccddeeff00",
      "bien_titre": "Villa R+1 moderne à Tevragh-Zeina",
      "bien_ville": "Nouakchott",
      "proprietaire_id": "918429d3-3966-4846-a1a7-baa9a5375b96",
      "agent_id": "aabbccdd-1122-3344-5566-77889900aabb",
      "type": "exclusif",
      "status": "actif",
      "commission_pourcentage": 5,
      "date_debut": "2026-11-01",
      "date_fin": "2027-05-01",
      "conditions_particulieres": "Clés remises à l'agence MPX",
      "date_creation": "2026-11-01T15:00:00Z"
    }
  ],
  "total": 1,
  "page": 1,
  "per_page": 20,
  "total_pages": 1
}
```

### 9.2 Créer un mandat
* **Méthode & URL :** `POST /mandats`
* **Accès :** Authentifié (Propriétaire du bien ou `admin`)
* **Règles métier :**
  * Crée le mandat directement au statut `actif`, génère une référence séquentielle `MAN-YYYY-XXXXX`, rattache `bien.mandat_id` et envoie une notification in-app à l'agent assigné.
  * `date_fin` doit être strictement postérieure à `date_debut` (`400 VALIDATION_ERROR`).
  * Anti-conflit d'exclusivité (`409 CONFLICT`) : impossible de créer un mandat si un mandat `exclusif` / `vente_exclusive` actif existe déjà sur le bien, ou de créer un mandat exclusif lorsqu'un mandat `simple` actif est déjà en cours.

#### Corps de la requête
```json
{
  "bien_id": "11223344-5566-7788-99aa-bbccddeeff00",
  "agent_id": "aabbccdd-1122-3344-5566-77889900aabb",
  "type": "exclusif",
  "commission_pourcentage": 5,
  "date_debut": "2026-11-01",
  "date_fin": "2027-05-01",
  "conditions_particulieres": "Clés remises à l'agence MPX"
}
```
*(Réponse `201 Created` : retourne l'objet `Mandat` créé).*

### 9.3 Modifier le statut d'un mandat
* **Méthode & URL :** `PATCH /mandats/:id/status`
* **Accès :** Authentifié (Propriétaire du bien, agent assigné ou `admin`)
* **Comportement :** Met à jour le statut (`actif`, `suspendu`, `resilie`, `expire`). En cas de passage à `resilie` ou `expire`, détache automatiquement `bien.mandat_id` et notifie l'autre partie au contrat.

#### Corps de la requête
```json
{
  "status": "resilie"
}
```
*(Réponse `200 OK` : retourne l'objet `Mandat` mis à jour).*

---

## 10. Endpoints Opérations & Missions Terrain (`/missions`)

### 10.1 Lister les missions
* **Méthode & URL :** `GET /missions?status=assignee&page=1&per_page=20`
* **Accès :** Authentifié (`agent_terrain` voit ses missions assignées ; `admin` et `verificateur` voient toutes les missions)
* **Paramètre optionnel :** `status` (`assignee`, `en_cours`, `terminee`, `annulee`).
* **Réponse (`200 OK`) :** Enveloppe paginée `PageResponse<Mission>`.

### 10.2 Assigner une mission terrain (Back-office)
* **Méthode & URL :** `POST /missions`
* **Accès :** Authentifié (`admin` ou `verificateur` uniquement — `403 FORBIDDEN` sinon)
* **Comportement :** Crée une mission au statut `assignee` avec référence `MIS-YYYY-XXXXX`. Si le bien était au statut `soumis`, il passe automatiquement en `en_verification`. Notifie l'agent terrain assigné.

#### Corps de la requête
```json
{
  "bien_id": "11223344-5566-7788-99aa-bbccddeeff00",
  "agent_id": "aabbccdd-1122-3344-5566-77889900aabb",
  "type": "verification_physique",
  "date_planifiee": "2026-11-02T10:00:00Z"
}
```
*(Réponse `201 Created` : retourne l'objet `Mission` complet).*

### 10.3 Détail d'une mission & bien associé
* **Méthode & URL :** `GET /missions/:id`
* **Accès :** Authentifié (Agent assigné, `admin` ou `verificateur`)
* **Particularité :** Inclut l'objet `bien` complet avec ses **coordonnées GPS exactes non floutées** et les coordonnées propriétaire déverrouillées pour permettre l'intervention sur site.

```json
{
  "id": "c7d8e9f0-1234-4567-89ab-cdef01234567",
  "reference": "MIS-2026-00001",
  "type": "verification_physique",
  "status": "en_cours",
  "agent_id": "aabbccdd-1122-3344-5566-77889900aabb",
  "bien_id": "11223344-5566-7788-99aa-bbccddeeff00",
  "bien": {
    "id": "11223344-5566-7788-99aa-bbccddeeff00",
    "reference": "MPX-2026-00001",
    "titre": "Villa R+1 moderne à Tevragh-Zeina",
    "coordonnees_exactes": true,
    "coordonnees": {
      "latitude": 18.1024,
      "longitude": -15.9785
    }
  },
  "rapport": "Bornage conforme au titre foncier, accès goudronné vérifié.",
  "localisation_visite": {
    "latitude": 18.10245,
    "longitude": -15.97848
  },
  "precision_m": 4.5,
  "photos": [
    "http://localhost:8080/uploads/properties/11223344-5566-7788-99aa-bbccddeeff00/missions/c7d8e9f0-1234-4567-89ab-cdef01234567/visite-1.jpg"
  ],
  "checklist": {
    "acces_route": true,
    "bornes_visibles": true,
    "eau_electricite": true
  },
  "date_planifiee": "2026-11-02T10:00:00Z",
  "date_realisee": null,
  "date_creation": "2026-11-01T15:05:00Z"
}
```

### 10.4 Exécuter / Clôturer une mission
* **Méthode & URL :** `PATCH /missions/:id`
* **Accès :** Authentifié (Agent assigné, `admin` ou `verificateur`)
* **Comportement :** Met à jour le statut (`assignee`, `en_cours`, `terminee`, `annulee`), le rapport d'inspection, le relevé GPS PostGIS `geography(Point, 4326)` de la visite, la précision GPS en mètres et la checklist JSONB. Lorsque `status` passe à `"terminee"`, renseigne automatiquement `date_realisee` et envoie une notification au propriétaire du bien.

#### Corps de la requête
```json
{
  "status": "terminee",
  "rapport": "Bornage conforme au titre foncier, accès goudronné vérifié.",
  "localisation_visite": {
    "latitude": 18.10245,
    "longitude": -15.97848
  },
  "precision_m": 4.5,
  "checklist": {
    "acces_route": true,
    "bornes_visibles": true,
    "eau_electricite": true
  }
}
```
*(Réponse `200 OK` : retourne l'objet `Mission` mis à jour).*

### 10.5 Téléverser les photos de vérification
* **Méthode & URL :** `POST /missions/:id/photos`
* **Accès :** Authentifié (Agent assigné, `admin` ou `verificateur`)
* **Content-Type :** `multipart/form-data`
* **Champ fichier :** `photos` (tableau de fichiers JPEG, PNG ou WebP, max 5 Mo par photo, plafond cumulé de 15 photos par mission).

#### Réponse (`201 Created`)
```json
{
  "photos": [
    "http://localhost:8080/uploads/properties/11223344-5566-7788-99aa-bbccddeeff00/missions/c7d8e9f0-1234-4567-89ab-cdef01234567/visite-1.jpg",
    "http://localhost:8080/uploads/properties/11223344-5566-7788-99aa-bbccddeeff00/missions/c7d8e9f0-1234-4567-89ab-cdef01234567/visite-2.jpg"
  ]
}
```

---

## 11. Référentiels Publics (`/v1/cities` & `/v1/property-types`)

Ces endpoints publics alimentent les sélecteurs (pickers) de l'application mobile.

* **`GET /v1/cities`** *(alias `GET /cities`)* — Liste des villes actives (FR & AR) :
  ```json
  [
    { "id": "uuid", "nom_fr": "Nouakchott", "nom_ar": "نواكشوط", "actif": true },
    { "id": "uuid", "nom_fr": "Nouadhibou", "nom_ar": "نواذيبو", "actif": true }
  ]
  ```
* **`GET /v1/property-types`** *(alias `GET /property-types`)* — Liste des types de biens actifs :
  ```json
  [
    { "id": "uuid", "code": "terrain", "nom_fr": "Terrain", "nom_ar": "أرض", "icone": "terrain", "actif": true }
  ]
  ```

---

## 12. Endpoints Back-Office Administrateur (`/v1/admin/**`)

> **Sécurité & Audit :**
> * Tous les endpoints `/v1/admin/**` *(alias `/admin/**`)* exigent un JWT valide avec le rôle **`admin`**, **`super_admin`** ou **`administrateur`** (`403 FORBIDDEN` sinon).
> * Toutes les actions sensibles (modération KYC, gestion des rôles, créations/modifications/désactivations/suppressions) sont automatiquement enregistrées dans `public.audit_log`.

### 12.1 Gestion des Utilisateurs & Comptes de test

| Méthode & URL | Paramètres / Corps | Description |
| :--- | :--- | :--- |
| `GET /v1/admin/users` | `?role=&kyc=&plan=&q=&page=1&per_page=20` | Liste paginée de tous les utilisateurs (filtre `kyc` accepte `true`, `false` ou `non_verifie\|en_attente\|approuve\|refuse`) |
| `GET /v1/admin/users/:id` | — | Détail complet d'un utilisateur (`UserDto`) |
| `PUT /v1/admin/users/:id` | `{ "role": "...", "statut": "actif\|inactif\|suspendu", "plan": "..." }` | Met à jour le rôle, le statut actif/suspendu ou le plan d'un utilisateur |
| `DELETE /v1/admin/users/:id` | — | Désactive logiquement un utilisateur (`est_actif = false`) |
| `PUT /v1/admin/users/:id/role` | `{ "role_id": "uuid" }` | Assigne un rôle référentiel (et ses permissions) à un utilisateur |
| `POST /v1/admin/users/test` | `{ "nom": "...", "prenom": "...", "telephone": "+222...", "email": "...", "role": "notaire", "kyc_verifie": true }` | Crée un utilisateur fictif pour tests (`201 Created`) |

---

### 12.2 Annonces & Statistiques Dashboard

* **`GET /v1/admin/properties`** — Liste paginée de toutes les annonces (tous statuts confondus : `brouillon`, `soumis`, `en_verification`, `publie`, etc.)
  * **Query Params :** `?status=&type=&ville=&owner_id=&page=1&per_page=20`
* **`GET /v1/admin/dashboard/stats`** — Statistiques globales de la plateforme :
  ```json
  {
    "total_users": 124,
    "total_properties": 87,
    "total_subscriptions_actives": 18,
    "revenus_mois": 245000.00,
    "kyc_en_attente": 6,
    "annonces_en_attente": 9
  }
  ```

---

### 12.3 Types de Biens

| Méthode & URL | Corps | Description |
| :--- | :--- | :--- |
| `GET /v1/admin/property-types` | — | Liste complète des types de biens (actifs et inactifs) |
| `POST /v1/admin/property-types` | `{ "nom_fr": "Terrain", "nom_ar": "أرض", "icone": "terrain", "actif": true }` | Crée un nouveau type de bien (`201 Created`) |
| `PUT /v1/admin/property-types/:id` | `{ "nom_fr": "...", "nom_ar": "...", "icone": "...", "actif": true }` | Modifie un type de bien |
| `DELETE /v1/admin/property-types/:id` | — | Supprime un type de bien (`409 CONFLICT` s'il est utilisé par des annonces actives) |

---

### 12.4 Villes FR/AR

| Méthode & URL | Corps | Description |
| :--- | :--- | :--- |
| `GET /v1/admin/cities` | — | Liste complète des villes (admin) |
| `POST /v1/admin/cities` | `{ "nom_fr": "Nouakchott", "nom_ar": "نواكشوط", "actif": true }` | Ajoute une ville (`201 Created`) |
| `PUT /v1/admin/cities/:id` | `{ "nom_fr": "...", "nom_ar": "...", "actif": true }` | Modifie une ville |
| `DELETE /v1/admin/cities/:id` | — | Supprime une ville |

---

### 12.5 Modération KYC

* **`GET /v1/admin/kyc`** — Liste paginée des dossiers KYC (`?statut=en_attente|approuve|refuse&page=1&per_page=20`)
* **`GET /v1/admin/kyc/:userId`** — Détail complet du dossier KYC :
  ```json
  {
    "user_id": "918429d3-3966-4846-a1a7-baa9a5375b96",
    "nom": "Mint Salem",
    "prenom": "Amina",
    "nni": "9876543210",
    "photo_recto_url": "http://localhost:8080/uploads/kyc/.../recto.jpg",
    "photo_verso_url": "http://localhost:8080/uploads/kyc/.../verso.jpg",
    "photo_selfie_url": "http://localhost:8080/uploads/kyc/.../selfie.jpg",
    "statut": "en_attente",
    "date_soumission": "2026-12-01T00:00:00Z",
    "motif_refus": null
  }
  ```
* **`PATCH /v1/admin/kyc/:userId`** — Approuver ou refuser un dossier KYC *(notifie l'utilisateur in-app, met à jour les documents et journalise l'action)* :
  ```json
  { "statut": "approuve" }
  ```
  *Ou en cas de refus (`motif_refus` obligatoire) :*
  ```json
  { "statut": "refuse", "motif_refus": "Photo recto illisible" }
  ```

---

### 12.6 Agents de Terrain & Négociateurs

> Gérés exclusivement depuis le back-office administrateur (retirés du self-service mobile `PUT /v1/users/me/role`).

| Méthode & URL | Paramètres / Corps | Description |
| :--- | :--- | :--- |
| `GET /v1/admin/agents` | `?type=terrain\|negociateur&zone=&page=1&per_page=20` | Liste paginée des agents |
| `POST /v1/admin/agents` | `{ "user_id": "uuid", "zone": "Tevragh Zeina", "type": "terrain\|negociateur" }` | Crée un agent et synchronise le rôle de l'utilisateur (`201 Created`) |
| `PUT /v1/admin/agents/:id` | `{ "zone": "...", "type": "terrain\|negociateur", "est_actif": true }` | Met à jour un agent |
| `DELETE /v1/admin/agents/:id` | — | Désactive un agent (`est_actif = false`) |
| `GET /v1/admin/agents/:id/missions` | `?page=1&per_page=20` | Liste paginée des missions terrain de l'agent |
| `GET /v1/admin/agents/:id/stats` | — | Statistiques de performance de l'agent |

#### Réponse `GET /v1/admin/agents/:id/stats`
```json
{
  "missions_total": 12,
  "missions_completees": 9,
  "mandats_actifs": 4,
  "taux_completion": 75.0
}
```

---

### 12.7 Rôles & Permissions

| Méthode & URL | Corps | Description |
| :--- | :--- | :--- |
| `GET /v1/admin/roles` | — | Liste de tous les rôles (incluant `notaire`, `expert_foncier`, `avocat`, `super_admin`, etc.) |
| `POST /v1/admin/roles` | `{ "nom": "notaire", "description": "Accès aux documents fonciers et validation de titres", "permissions": ["view_documents", "validate_titres", "view_properties"] }` | Crée un nouveau rôle (`201 Created`) |
| `PUT /v1/admin/roles/:id` | `{ "nom": "...", "description": "...", "permissions": ["..."] }` | Met à jour un rôle |
| `DELETE /v1/admin/roles/:id` | — | Supprime un rôle non système (`403` si rôle système, `409` si encore assigné) |

---

### 12.8 Titres Fonciers

* **`GET /v1/admin/titres-fonciers`** — Liste paginée des titres fonciers enregistrés (`?type_titre=titre_foncier|permis_occuper|concession|autre&q=&page=1&per_page=20`)
* **`GET /v1/admin/titres-fonciers/:reference`** — Consulter un titre foncier par sa référence (ex. `TF-12345-NKC`) :
  ```json
  {
    "titre_foncier": "TF-12345-NKC",
    "type_titre": "titre_foncier",
    "bien_id": "550e8400-e29b-41d4-a716-446655440000",
    "bien_reference": "FM-2026-00001",
    "bien_titre": "Terrain angle Tevragh Zeina",
    "ville": "Nouakchott",
    "ville_ar": "نواكشوط",
    "statut_bien": "publie",
    "est_verifie": true,
    "proprietaire_id": "918429d3-3966-4846-a1a7-baa9a5375b96",
    "proprietaire_nom": "Ely Ould Vall",
    "documents": [],
    "date_creation": "2026-12-07T11:30:00Z"
  }
  ```

---

## 13. Documentation Interactive OpenAPI / Swagger UI (`/api/docs`)

Conformément à la **Checklist Backend §13 (#14)** du Contrat API, la spécification **OpenAPI 3.1** et l'interface interactive **Swagger UI** sont accessibles publiquement sans authentification préalable :

| Ressource | URL locale | Description |
| :--- | :--- | :--- |
| **Swagger UI interactif** | `http://localhost:8080/api/docs` | Interface graphique permettant d'explorer les schémas JSON et de tester tous les endpoints avec un jeton `Bearer` via le bouton **Authorize** |
| **Spécification JSON OpenAPI 3.1** | `http://localhost:8080/v3/api-docs` | Schéma JSON complet importable directement dans Postman, Insomnia ou des générateurs de clients HTTP |

---

## 14. Structure des Tokens JWT, Objet `User` & Enums

### Claims contenus dans l'`access_token`
```json
{
  "sub": "918429d3-3966-4846-a1a7-baa9a5375b96",
  "role": "particulier",
  "plan": "gratuit",
  "type": "access",
  "iat": 1761250750,
  "exp": 1761254350
}
```

### Valeurs des Enums & Référentiels principaux
* **`UserRole` (référentiel dynamique `role`) :** `particulier`, `proprietaire`, `apporteur`, `agent_terrain`, `negociateur`, `verificateur`, `gestionnaire_locatif`, `notaire`, `expert_foncier`, `avocat`, `admin`, `super_admin` *(extensible via `/v1/admin/roles`)*
* **`StatutKyc` :** `non_verifie`, `en_attente`, `approuve`, `refuse`
* **`PropertyType` (référentiel dynamique `type_bien`) :** `terrain`, `maison`, `appartement`, `bureau`, `commercial`, `villa`, `immeuble`, `ferme`, `entrepot`, `autre` *(extensible via `/v1/admin/property-types`)*
* **`PropertyStatus` :** `brouillon`, `soumis`, `en_verification`, `verifie`, `rejete`, `publie`, `vendu`, `loue`, `archive`
* **`TransactionType` :** `vente`, `location`, `colocation`
* **`TypeTitreFoncier` :** `titre_foncier`, `permis_occuper`, `concession`, `autre`
* **`TypeAgent` :** `terrain`, `negociateur`
* **`DocumentType` :** `titre_foncier`, `acte_vente`, `permis_construire`, `photo`, `plan`, `autre`
* **`SubscriptionPlan` :** `gratuit`, `basic`, `premium`, `vip`
* **`MandatType` :** `simple`, `exclusif`, `vente_simple`, `vente_exclusive`, `location`, `gestion_locative`
* **`MandatStatus` :** `actif`, `expire`, `resilie`, `suspendu`
* **`MissionType` :** `verification_physique`, `visite_initiale`, `reportage_media`, `releve_gps`, `constat_etat`, `visite_accompagnee`
* **`MissionStatus` :** `assignee`, `en_cours`, `terminee`, `annulee`

---

## 15. Format Standardisé des Erreurs & Localisation (`fr` / `ar`)

```json
{
  "code": "VALIDATION_ERROR",
  "message": "Format invalide, attendu: +222XXXXXXXX",
  "details": {
    "telephone": [
      "Format invalide, attendu: +222XXXXXXXX"
    ]
  }
}
```

| Code HTTP | Code `code` JSON | Cas d'usage |
| :---: | :--- | :--- |
| `400` | `VALIDATION_ERROR` | Champ manquant, format invalide (`details` par champ en `snake_case`) ou JSON mal formé |
| `401` | `UNAUTHORIZED` | OTP invalide/expiré, `access_token` manquant/expiré, ou `refresh_token` déjà consommé |
| `403` | `FORBIDDEN` | Compte suspendu, **KYC non vérifié (`kyc_verifie == false`) lors de `POST /v1/properties`**, tentative d'auto-attribution d'un rôle admin/agent, plafond d'annonces atteint, ou rôle insuffisant |
| `404` | `NOT_FOUND` | URL ou ressource inexistante (ou bien non publié appartenant à un tiers) |
| `409` | `CONFLICT` | Doublon (numéro, email, nom de groupe/ville/rôle/type), suppression d'un rôle/type encore utilisé, ou conflit d'exclusivité de mandat |
| `413` | `FILE_TOO_LARGE` | Fichier supérieur à la taille maximale autorisée (5 Mo par photo de bien/mission, 10 Mo pour documents/KYC) |
| `429` | `RATE_LIMITED` | Plus de 3 demandes d'OTP par minute (inclut le header HTTP `Retry-After`) |
| `500` | `INTERNAL_ERROR` | Erreur interne du serveur (aucune trace technique exposée) |

---

## 16. Enveloppe de Pagination & Coordonnées GPS

```json
{
  "data": [],
  "total": 142,
  "page": 1,
  "per_page": 20,
  "total_pages": 8
}
```

Coordonnées géographiques PostGIS (`geography(Point, 4326)`) :
```json
{
  "latitude": 18.0735,
  "longitude": -15.9582
}
```
