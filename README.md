# Contact API — Spring Boot

API REST pour le formulaire de contact du site [intidhar-snoussi-avocate.tn](https://www.intidhar-snoussi-avocate.tn).

## Structure du projet

```
contact-api/
├── src/main/java/tn/avocat/contactapi/
│   ├── ContactApiApplication.java      ← Point d'entrée Spring Boot
│   ├── controller/
│   │   └── ContactController.java      ← Endpoint REST POST /api/contact
│   ├── service/
│   │   └── ContactService.java         ← Logique métier + anti-spam
│   ├── repository/
│   │   └── ContactRepository.java      ← Accès base de données (JPA)
│   ├── entity/
│   │   └── Contact.java                ← Table PostgreSQL
│   ├── dto/
│   │   ├── ContactDTO.java             ← Données formulaire + validation
│   │   └── ApiResponse.java            ← Format de réponse standardisé
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java ← Gestion globale des erreurs
│   │   └── SpamException.java          ← Exception anti-spam
│   └── config/
│       └── SecurityConfig.java         ← CORS + Spring Security
├── src/main/resources/
│   └── application.properties          ← Configuration (DB, CORS, port)
├── frontend/
│   └── contact-form.html               ← Formulaire HTML + JS à intégrer
├── Dockerfile                           ← Build + déploiement conteneurisé
└── pom.xml                              ← Dépendances Maven
```

## Prérequis

- Java 17+
- Maven 3.8+
- PostgreSQL (ou compte Neon gratuit : https://neon.tech)

---

## Lancer en local

### 1. Créer la base de données locale

```sql
CREATE DATABASE contactdb;
```

### 2. Configurer application.properties

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/contactdb
spring.datasource.username=postgres
spring.datasource.password=votre_mot_de_passe
app.cors.allowed-origin=http://localhost:3000
```

### 3. Lancer

```bash
mvn spring-boot:run
```

### 4. Tester

```bash
curl -X POST http://localhost:8080/api/contact \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Fatma Ben Ali",
    "email": "fatma@example.com",
    "message": "Bonjour, je souhaite prendre rendez-vous."
  }'
```

Réponse attendue :
```json
{"success": true, "message": "Votre message a bien été envoyé..."}
```

---

## Déploiement sur Render

### Étape 1 — Base de données (Neon)

1. Créer un compte sur https://neon.tech (gratuit)
2. Créer un projet → récupérer la **DATABASE_URL** au format :
   ```
   postgresql://user:password@ep-xxx.neon.tech/dbname?sslmode=require
   ```

### Étape 2 — Déploiement sur Render

1. Pousser le code sur GitHub
2. Sur [render.com](https://render.com) → **New → Web Service**
3. Connecter votre repo GitHub
4. Configurer :
   - **Runtime** : Docker (utilise le Dockerfile)  
     *OU* **Build Command** : `mvn clean package -DskipTests`  
     *OU* **Start Command** : `java -jar target/contact-api.jar`
5. Ajouter les **variables d'environnement** :

| Variable | Valeur |
|---|---|
| `DATABASE_URL` | URL Neon complète |
| `DB_USERNAME` | Utilisateur Neon |
| `DB_PASSWORD` | Mot de passe Neon |
| `PORT` | Render l'injecte automatiquement |

### Étape 3 — Intégration frontend

Dans `frontend/contact-form.html`, remplacer :
```javascript
const API_BASE_URL = 'https://votre-service.onrender.com';
```
par l'URL Render de votre service (ex: `https://contact-api-abc123.onrender.com`).

Puis intégrer le formulaire dans votre HTML existant (copier le `<form>` et le `<script>`).

---

## Sécurité

| Mesure | Implémentation |
|---|---|
| CORS restrictif | Uniquement `intidhar-snoussi-avocate.tn` |
| CSRF désactivé | API REST stateless, pas de cookies |
| Validation entrées | `@Valid` + annotations Jakarta |
| Honeypot anti-bot | Champ `website` invisible côté client |
| Rate limiting IP | Max 3 messages / 10 min par IP |
| Logs sécurisés | IP loggée, stack trace jamais exposée |

---

## Variables d'environnement requises en production

```bash
DATABASE_URL=postgresql://user:pass@host/db?sslmode=require
DB_USERNAME=user
DB_PASSWORD=pass
```

Le `PORT` est injecté automatiquement par Render.
