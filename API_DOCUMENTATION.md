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
   - [4.6 Enregistrer un token push FCM/APNs (`PUT /v1/users/me/device`)](#46-enregistrer-un-token-push-fcmapns)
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
6. [Structure des Tokens JWT & Objet `User`](#6-structure-des-tokens-jwt--objet-user)
7. [Format Standardisé des Erreurs & Localisation (`fr` / `ar`)](#7-format-standardisé-des-erreurs--localisation-fr--ar)
8. [Enveloppe de Pagination & Coordonnées GPS](#8-enveloppe-de-pagination--coordonnées-gps)

---

## 1. Conventions Générales & Configuration

### URLs de base
| Environnement | Base URL |
| :--- | :--- |
| **Développement local** | `http://localhost:8080/v1` *(supporte également `http://localhost:8080` sans `/v1` sur `/auth/*`, `/users/*` et `/properties/*`)* |
| **Production** | `https://api.fonciermauritanie.mr/v1` |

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

L'authentification s'effectue **sans mot de passe** en 2 étapes par SMS OTP. Si le numéro de téléphone n'est pas encore enregistré, **le compte utilisateur est créé automatiquement** lors de la validation du premier code OTP avec le rôle `particulier` et l'abonnement `gratuit`.

```mermaid
sequenceDiagram
    autonumber
    participant App as Client HTTP
    participant API as Backend API (/v1/auth)
    participant DB as PostgreSQL

    App->>API: POST /v1/auth/request-otp { "telephone": "+22237123456" }
    API-->>App: 200 OK { "message": "OTP envoyé", "expires_in": 300 }
    
    Note over App,API: En environnement de dev : le code OTP est affiché dans la console backend<br/>et le code fixe "123456" est accepté.

    App->>API: POST /v1/auth/verify-otp { "telephone": "+22237123456", "otp": "123456" }
    API->>DB: Recherche ou auto-création de l'utilisateur
    API-->>App: 200 OK { "access_token", "refresh_token", "user": { ... } }

    Note over App,API: Lorsque l'access_token expire (401 UNAUTHORIZED) :
    App->>API: POST /v1/auth/refresh { "refresh_token": "<ancien_refresh_token>" }
    API-->>App: 200 OK { "access_token": "<nouveau>", "refresh_token": "<nouveau>" }
```

---

## 3. Endpoints d'Authentification (`/v1/auth`)

### 3.1 Demander un code OTP

Génère et envoie un code OTP à 6 chiffres valable **5 minutes (300 secondes)**.

* **Méthode & URL :** `POST /v1/auth/request-otp`
* **Accès :** Public
* **Rate Limiting :** Maximum **3 demandes par minute** et par numéro de téléphone. Au-delà, l'API retourne `429 Too Many Requests` avec le header `Retry-After` (en secondes).

#### Corps de la requête (Request Body)
```json
{
  "telephone": "+22237123456"
}
```
> **Contrainte :** Le numéro doit obligatoirement commencer par l'indicatif mauritanien `+222` suivi de 8 chiffres (`^\+222\d{8}$`).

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
  -d '{"telephone": "+22237123456"}'
```

---

### 3.2 Vérifier le code OTP & Se connecter

Vérifie le code OTP à 6 chiffres, crée automatiquement l'utilisateur s'il s'agit de sa première connexion, et retourne le couple de jetons JWT ainsi que le profil utilisateur complet.

* **Méthode & URL :** `POST /v1/auth/verify-otp`
* **Accès :** Public

#### Mode Développement (`dev`)
1. Le code aléatoire généré lors de `/request-otp` est affiché dans les logs du serveur :
   `[OTP SMS SIMULATION] Téléphone: +22237123456 | Code généré: 849201 (ou code dev: 123456)`
2. Le code de test universel **`123456`** est également accepté en local.

#### Corps de la requête (Request Body)
```json
{
  "telephone": "+22237123456",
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
    "photo_url": null,
    "nni": null,
    "kyc_verifie": false,
    "date_inscription": "2026-10-23T20:19:10.809200Z",
    "derniere_connexion": "2026-10-23T20:19:10.825100Z",
    "plan": "gratuit",
    "langue": "fr"
  }
}
```

---

### 3.3 Rafraîchir la session (Rotation du Refresh Token)

Permet d'obtenir un nouvel `access_token` (1h) et un nouveau `refresh_token` (30j) sans redemander de code SMS à l'utilisateur.

* **Méthode & URL :** `POST /v1/auth/refresh`
* **Accès :** Public (authentifié par le `refresh_token` fourni dans le corps)
* **Règle de sécurité importante (Rotation stricte) :** Chaque `refresh_token` est à **usage unique**. Dès qu'il est utilisé sur `/v1/auth/refresh`, il est immédiatement invalidé et remplacé par le nouveau `refresh_token` retourné dans la réponse.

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

* **Méthode & URL :** `POST /v1/auth/logout`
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

## 4. Endpoints Utilisateurs, Profils, Rôles & KYC (`/v1/users/me`)

> **Authentification requise :** Tous les endpoints ci-dessous exigent le header `Authorization: Bearer <access_token>`.

### 4.1 Récupérer mon profil
* **Méthode & URL :** `GET /v1/users/me`
* **Accès :** Authentifié (`Bearer <access_token>`)

```bash
curl -X GET http://localhost:8080/v1/users/me \
  -H "Authorization: Bearer <access_token>"
```

---

### 4.2 Mettre à jour mon profil
* **Méthode & URL :** `PUT /v1/users/me`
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
* **Méthode & URL :** `POST /v1/users/me/photo`
* **Content-Type :** `multipart/form-data` (champ `photo`, `image/jpeg`, `image/png` ou `image/webp`, max **10 Mo**)

```bash
curl -X POST http://localhost:8080/v1/users/me/photo \
  -H "Authorization: Bearer <access_token>" \
  -F "photo=@/chemin/vers/avatar.jpg"
```

---

### 4.4 Changer de rôle
* **Méthode & URL :** `PUT /v1/users/me/role`
* **Rôles autorisés :** `particulier`, `proprietaire`, `apporteur`, `agent_terrain`, `negociateur`, `verificateur`, `gestionnaire_locatif`
* **Sécurité :** Toute tentative d'envoyer `{"role": "admin"}` retourne **`403 FORBIDDEN`**.

```json
{
  "role": "proprietaire"
}
```

---

### 4.5 Soumettre les documents KYC
* **Méthode & URL :** `POST /v1/users/me/kyc`
* **Content-Type :** `multipart/form-data` (`nni` à 10 chiffres + fichiers `recto`, `verso`, `selfie`)

```bash
curl -X POST http://localhost:8080/v1/users/me/kyc \
  -H "Authorization: Bearer <access_token>" \
  -F "nni=1234567890" \
  -F "recto=@/chemin/vers/cni_recto.jpg" \
  -F "verso=@/chemin/vers/cni_verso.jpg" \
  -F "selfie=@/chemin/vers/selfie.jpg"
```

---

### 4.6 Enregistrer un token push FCM/APNs
* **Méthode & URL :** `PUT /v1/users/me/device`

```json
{
  "device_token": "fcm-token-xyz-123456"
}
```

---

## 5. Endpoints Biens Immobiliers, Recherche PostGIS & Favoris (`/v1/properties` & `/v1/users/me`)

> **Jeu de données de démonstration (Seed) :** Au démarrage en environnement de développement (`app.seed.enabled=true`), si aucun bien publié n'est présent, le serveur génère automatiquement **10 biens immobiliers réalistes** (Nouakchott & Nouadhibou) avec coordonnées PostGIS et photos.

### 5.1 Catalogue public & recherche multicritère

Retourne la liste paginée des biens au statut `publie`. Si un header `Authorization: Bearer <access_token>` est fourni, le booléen `est_favori` est calculé pour l'utilisateur connecté.

* **Méthode & URL :** `GET /v1/properties`
* **Accès :** Public (JWT optionnel)

#### Paramètres de requête (Query Params)
| Paramètre | Type | Défaut | Description |
| :--- | :--- | :---: | :--- |
| `type` | `string` | — | `terrain`, `maison`, `appartement`, `bureau`, `commercial`, `autre` |
| `transaction` | `string` | — | `vente`, `location`, `colocation` |
| `ville` | `string` | — | Filtre exact insensible à la casse (ex. `Nouakchott`, `Nouadhibou`) |
| `prix_min` | `number` | — | Prix minimum en MRU |
| `prix_max` | `number` | — | Prix maximum en MRU |
| `surface_min` | `number` | — | Surface minimale en m² |
| `chambres_min` | `integer` | — | Nombre minimal de chambres |
| `lat` & `lng` | `number` | — | Coordonnées GPS centre pour recherche radiale PostGIS (`ST_DWithin`) |
| `rayon_km` | `number` | `10` | Rayon de recherche en kilomètres autour de `(lat, lng)` |
| `tri` | `string` | `recent` | `recent`, `prix_asc`, `prix_desc`, `populaire` |
| `q` | `string` | — | Recherche plein texte sur titre, description, quartier, ville, référence |
| `page` | `integer` | `1` | Numéro de page (>= 1) |
| `per_page` | `integer` | `20` | Éléments par page (max `100`) |

#### Exemple d'appel (`cURL`)
```bash
curl -X GET "http://localhost:8080/v1/properties?type=maison&transaction=vente&ville=Nouakchott&tri=prix_asc&page=1&per_page=20"
```

---

### 5.2 Biens en vedette

Retourne les biens publiés disposant du badge `est_vip = true` ou `est_verifie = true`, triés par priorité VIP puis popularité.

* **Méthode & URL :** `GET /v1/properties/featured`
* **Accès :** Public (JWT optionnel)

```bash
curl -X GET "http://localhost:8080/v1/properties/featured?page=1&per_page=10"
```

---

### 5.3 Biens à proximité GPS PostGIS

Recherche géospatiale indexée (`GIST` sur `geography(Point, 4326)`) autour d'une position GPS, triée par distance réelle croissante (`distance_km`).

* **Méthode & URL :** `GET /v1/properties/nearby?lat=18.0900&lng=-15.9700&rayon_km=5`
* **Accès :** Public (JWT optionnel)
* **Paramètres obligatoires :** `lat` (`-90..90`) et `lng` (`-180..180`)
* **Paramètres optionnels :** `rayon_km` (défaut `10`), `type`, `transaction`, `page`, `per_page`

```bash
curl -X GET "http://localhost:8080/v1/properties/nearby?lat=18.0900&lng=-15.9700&rayon_km=5"
```

---

### 5.4 Détail complet d'un bien

Retourne le détail complet d'un bien, incluant l'objet `proprietaire` (sans exposer son numéro de téléphone ni son email avant déverrouillage), la liste `documents`, le compteur `nombre_vues` (**incrémenté automatiquement à chaque appel**) et `est_favori`.

* **Méthode & URL :** `GET /v1/properties/:id`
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
  "status": "publie",
  "transaction": "vente",
  "prix": 38000000.00,
  "devise": "MRU",
  "surface_m2": 480.00,
  "nombre_pieces": 7,
  "nombre_chambres": 5,
  "nombre_salles_bain": 4,
  "adresse": "Tevragh Zeina",
  "ville": "Nouakchott",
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

Crée une nouvelle annonce immobilière (`brouillon` par défaut, ou `soumis`), génère automatiquement sa référence unique `FM-AAAA-NNNNN` et calcule sa coordonnée floutée PostGIS.

* **Méthode & URL :** `POST /v1/properties`
* **Accès :** Authentifié (`Bearer <access_token>`)

#### Corps de la requête (Request Body)
```json
{
  "titre": "Villa 4 chambres Tevragh Zeina",
  "description": "Belle villa spacieuse avec cour arborée",
  "type": "maison",
  "transaction": "vente",
  "prix": 25000000,
  "surface_m2": 350,
  "nombre_pieces": 5,
  "nombre_chambres": 4,
  "nombre_salles_bain": 3,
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

#### Réponse `201 Created`
Retourne l'objet `PropertyDetail` complet créé.

---

### 5.6 Modifier un bien

Met à jour partiellement un bien existant. Seul le propriétaire du bien (ou un administrateur) est autorisé à effectuer cette opération (`403 FORBIDDEN` sinon).

* **Méthode & URL :** `PUT /v1/properties/:id`
* **Accès :** Authentifié — Propriétaire uniquement (`Bearer <access_token>`)

```bash
curl -X PUT http://localhost:8080/v1/properties/<property_id> \
  -H "Authorization: Bearer <access_token>" \
  -H "Content-Type: application/json" \
  -d '{"prix": 24000000, "status": "soumis"}'
```

---

### 5.7 Téléverser des photos de bien

Téléverse une ou plusieurs photos pour un bien immobilier en `multipart/form-data`.

* **Méthode & URL :** `POST /v1/properties/:id/photos`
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
curl -X POST http://localhost:8080/v1/properties/<property_id>/photos \
  -H "Authorization: Bearer <access_token>" \
  -F "photos=@/chemin/vers/photo1.jpg" \
  -F "photos=@/chemin/vers/photo2.jpg"
```

---

### 5.8 Modérer / Publier le statut d'un bien

Permet à un `verificateur` ou `admin` de faire évoluer le statut d'un bien (`en_verification`, `verifie`, `publie`, `rejete`, `vendu`, `loue`).

* **Méthode & URL :** `PATCH /v1/properties/:id/status`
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

* **Méthode & URL :** `GET /v1/users/me/properties?status=brouillon&page=1&per_page=20`
* **Accès :** Authentifié (`Bearer <access_token>`)

```bash
curl -X GET "http://localhost:8080/v1/users/me/properties?status=brouillon" \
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

## 6. Structure des Tokens JWT & Objet `User`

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

### Valeurs des Enums principaux
* **`UserRole` :** `particulier`, `proprietaire`, `apporteur`, `agent_terrain`, `negociateur`, `verificateur`, `gestionnaire_locatif`, `admin`
* **`PropertyType` :** `terrain`, `maison`, `appartement`, `bureau`, `commercial`, `autre`
* **`PropertyStatus` :** `brouillon`, `soumis`, `en_verification`, `verifie`, `rejete`, `publie`, `archive`
* **`TransactionType` :** `vente`, `location`, `colocation`
* **`SubscriptionPlan` :** `gratuit`, `basic`, `premium`, `vip`

---

## 7. Format Standardisé des Erreurs & Localisation (`fr` / `ar`)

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
| `403` | `FORBIDDEN` | Compte suspendu, tentative de modifier le bien d'un tiers, ou rôle insuffisant |
| `404` | `NOT_FOUND` | URL ou ressource inexistante (ou bien non publié appartenant à un tiers) |
| `409` | `CONFLICT` | Doublon (ex. numéro ou email déjà utilisé) |
| `413` | `FILE_TOO_LARGE` | Fichier supérieur à la taille maximale autorisée (5 Mo par photo de bien, 10 Mo pour documents/KYC) |
| `429` | `RATE_LIMITED` | Plus de 3 demandes d'OTP par minute (inclut le header HTTP `Retry-After`) |
| `500` | `INTERNAL_ERROR` | Erreur interne du serveur (aucune trace technique exposée) |

---

## 8. Enveloppe de Pagination & Coordonnées GPS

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
