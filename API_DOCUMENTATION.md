# Documentation API Backend — Foncier Mauritanie (MPX)

> **Version de l'API :** `v1`  
> **Stack Backend :** Java 17 · Spring Boot · PostgreSQL 17 / PostGIS 3.5 · Spring Security JWT  
> **Destinataires :** Équipes Frontend (React Native & Angular) et Backend

---

## Sommaire

1. [Conventions Générales & Configuration](#1-conventions-générales--configuration)
2. [Flux d'Authentification OTP (Vue d'ensemble)](#2-flux-dauthentification-otp-vue-densemble)
3. [Endpoints d'Authentification (`/v1/auth`)](#3-endpoints-dauthentification-v1auth)
   - [3.1 Demander un code OTP (`POST /v1/auth/request-otp`)](#31-demander-un-code-otp)
   - [3.2 Vérifier le code OTP & Se connecter (`POST /v1/auth/verify-otp`)](#32-vérifier-le-code-otp--se-connecter)
   - [3.3 Rafraîchir la session (`POST /v1/auth/refresh`)](#33-rafraîchir-la-session-rotation-du-refresh-token)
   - [3.4 Fermer la session (`POST /v1/auth/logout`)](#34-fermer-la-session)
4. [Structure des Tokens JWT & Objet `User`](#4-structure-des-tokens-jwt--objet-user)
5. [Format Standardisé des Erreurs & Localisation (`fr` / `ar`)](#5-format-standardisé-des-erreurs--localisation-fr--ar)
6. [Enveloppe de Pagination & Coordonnées GPS](#6-enveloppe-de-pagination--coordonnées-gps)

---

## 1. Conventions Générales & Configuration

### URLs de base
| Environnement | Base URL |
| :--- | :--- |
| **Développement local** | `http://localhost:8080/v1` *(supporte également `http://localhost:8080` sans `/v1` sur `/auth/*`)* |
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
    participant App as Frontend (React Native / Angular)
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
Pour faciliter les tests de l'équipe Frontend sans consommer de SMS :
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
* **Règle de sécurité importante (Rotation stricte) :** Chaque `refresh_token` est à **usage unique**. Dès qu'il est utilisé sur `/v1/auth/refresh`, il est immédiatement invalidé et remplacé par le nouveau `refresh_token` retourné dans la réponse. Le frontend doit donc **toujours écraser** l'ancien `refresh_token` stocké localement par le nouveau.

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

## 4. Structure des Tokens JWT & Objet `User`

### Claims contenus dans l'`access_token`
Le jeton `access_token` peut être décodé côté frontend pour lire les informations de session :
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

### Valeurs des Rôles (`role`) et Plans (`plan`)
* **Rôles (`UserRole`) :** `particulier`, `proprietaire`, `apporteur`, `agent_terrain`, `negociateur`, `verificateur`, `gestionnaire_locatif`, `admin`
* **Plans (`SubscriptionPlan`) :** `gratuit`, `basic`, `premium`, `vip`

---

## 5. Format Standardisé des Erreurs & Localisation (`fr` / `ar`)

Toutes les erreurs retournées par l'API respectent la structure unique suivante :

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

### Table des codes d'erreur HTTP
| Code HTTP | Code `code` JSON | Cas d'usage |
| :---: | :--- | :--- |
| `400` | `VALIDATION_ERROR` | Champ manquant, format invalide (`details` contient la liste des erreurs par champ en `snake_case`) ou JSON mal formé |
| `401` | `UNAUTHORIZED` | OTP invalide/expiré, `access_token` manquant/expiré, ou `refresh_token` déjà consommé |
| `403` | `FORBIDDEN` | Compte suspendu ou rôle insuffisant pour accéder à la ressource |
| `404` | `NOT_FOUND` | URL ou ressource inexistante |
| `409` | `CONFLICT` | Doublon (ex. numéro ou email déjà utilisé) |
| `413` | `FILE_TOO_LARGE` | Fichier téléversé supérieur à 10 Mo |
| `429` | `RATE_LIMITED` | Plus de 3 demandes d'OTP par minute (inclut le header HTTP `Retry-After`) |
| `500` | `INTERNAL_ERROR` | Erreur interne du serveur (aucune trace technique n'est exposée au client) |

---

## 6. Enveloppe de Pagination & Coordonnées GPS

Pour toutes les routes paginées, la réponse suit ce contrat :
```json
{
  "data": [],
  "total": 142,
  "page": 1,
  "per_page": 20,
  "total_pages": 8
}
```

Pour toutes les coordonnées géographiques PostGIS (`geography(Point, 4326)`), la sérialisation JSON suit le format :
```json
{
  "latitude": 18.0735,
  "longitude": -15.9582
}
```
