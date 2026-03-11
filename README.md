# 🏢 Gestion Commerciale – Spring Boot REST API

Application de gestion commerciale complète (clients, produits, commandes, factures) développée avec Spring Boot 3 et Maven.

---

## 🚀 Démarrage rapide

```bash
# Cloner / extraire le projet
cd gestion-commerciale

# Lancer avec Maven
./mvnw spring-boot:run

# Ou avec Java directement
mvn clean package
java -jar target/commercial-1.0.0.jar
```

L'application démarre sur **http://localhost:8080**

---

## 🔐 Authentification JWT

### Comptes pré-créés au démarrage

| Utilisateur | Mot de passe  | Rôle           |
|-------------|---------------|----------------|
| `admin`     | `admin123`    | ROLE_ADMIN     |
| `manager`   | `manager123`  | ROLE_MANAGER   |
| `user`      | `user123`     | ROLE_USER      |

### Se connecter

```bash
POST /api/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```

Réponse :
```json
{
  "token": "eyJhbGci...",
  "tokenType": "Bearer",
  "username": "admin",
  "role": "ROLE_ADMIN"
}
```

Utiliser le token dans les requêtes suivantes :
```
Authorization: Bearer <token>
```

---

## 📖 Documentation API (Swagger)

Une fois l'application lancée :
- **Swagger UI** : http://localhost:8080/swagger-ui.html
- **OpenAPI JSON** : http://localhost:8080/api-docs
- **H2 Console** : http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:gestiondb`)

---

## 🗂️ Architecture du projet

```
src/main/java/com/gestion/commercial/
│
├── config/               # Sécurité, Audit, OpenAPI, DataInitializer
├── controller/           # Couche Présentation (REST Controllers)
├── dto/                  # Objets de transfert (Request/Response)
├── entity/               # Entités JPA (couche Persistance)
├── exception/            # Exceptions métier + GlobalExceptionHandler
├── repository/           # Interfaces JPA Repository (DAO)
├── security/             # JWT Utils + Authentication Filter
└── service/              # Interfaces + Implémentations (couche Métier)
    └── impl/
```

---

## 📋 Endpoints principaux

### Clients `/api/clients`
| Méthode  | URL                         | Rôle requis     | Description              |
|----------|-----------------------------|-----------------|--------------------------|
| GET      | `/api/clients`              | Authentifié     | Lister tous              |
| GET      | `/api/clients/actifs`       | Authentifié     | Lister actifs            |
| GET      | `/api/clients/{id}`         | Authentifié     | Détail                   |
| GET      | `/api/clients/rechercher?q=` | Authentifié    | Recherche                |
| POST     | `/api/clients`              | Authentifié     | Créer                    |
| PUT      | `/api/clients/{id}`         | Authentifié     | Modifier                 |
| PATCH    | `/api/clients/{id}/desactiver` | Authentifié  | Désactiver               |
| DELETE   | `/api/clients/{id}`         | ADMIN           | Supprimer                |

### Produits `/api/produits`
| Méthode  | URL                         | Rôle requis         |
|----------|-----------------------------|---------------------|
| GET      | `/api/produits`             | Authentifié         |
| GET      | `/api/produits/stock-bas`   | Authentifié         |
| POST     | `/api/produits`             | ADMIN / MANAGER     |
| PUT      | `/api/produits/{id}`        | ADMIN / MANAGER     |
| DELETE   | `/api/produits/{id}`        | ADMIN               |

### Commandes `/api/commandes`
| Méthode  | URL                             | Description                    |
|----------|---------------------------------|--------------------------------|
| POST     | `/api/commandes`                | Créer commande                 |
| PATCH    | `/api/commandes/{id}/valider`   | Valider (décrémente stock)     |
| PATCH    | `/api/commandes/{id}/annuler`   | Annuler (restitue stock)       |
| PATCH    | `/api/commandes/{id}/statut`    | Changer statut (workflow)      |

### Factures `/api/factures`
| Méthode  | URL                             | Description                    |
|----------|---------------------------------|--------------------------------|
| POST     | `/api/factures`                 | Générer depuis commande validée|
| PATCH    | `/api/factures/{id}/emettre`    | Passer en statut EMISE         |
| PATCH    | `/api/factures/{id}/paiement`   | Enregistrer un paiement        |
| GET      | `/api/factures/en-retard`       | Factures impayées échues       |

---

## 🔄 Workflow des commandes

```
EN_ATTENTE → EN_COURS → VALIDEE → EXPEDIEE → LIVREE
     ↓            ↓        ↓
   ANNULEE     ANNULEE   ANNULEE
```

La validation décrémente automatiquement le stock. L'annulation d'une commande validée restitue le stock.

## 💳 Workflow des factures

```
BROUILLON → EMISE → ENVOYEE → PAYEE
                ↓
             ANNULEE
```

---

## ⚙️ Configuration production (MySQL)

Dans `application.properties`, remplacer la configuration H2 par :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gestion_commerciale
spring.datasource.username=votre_user
spring.datasource.password=votre_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=false
```

---

## ✅ Fonctionnalités implémentées

- [x] Authentification JWT stateless
- [x] Gestion des rôles (ADMIN / MANAGER / USER)
- [x] CRUD complet (Clients, Produits, Commandes, Factures)
- [x] Relations JPA (OneToMany, ManyToOne, OneToOne)
- [x] Validation des données (@Valid, annotations Jakarta)
- [x] Interdiction de suppression si dépendances
- [x] Historique des opérations
- [x] Gestion des états et workflow (commandes + factures)
- [x] Transactions sécurisées (@Transactional)
- [x] Gestion des exceptions métier (GlobalExceptionHandler)
- [x] Architecture en couches (Controller / Service / Repository)
- [x] Pagination et tri sur tous les endpoints
- [x] Documentation Swagger / OpenAPI
- [x] Données de test au démarrage
