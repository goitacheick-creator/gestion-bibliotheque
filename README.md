# 📚 Gestion de Bibliothèque

Application complète de gestion d'une bibliothèque développée avec **Spring Boot 3**, **Spring Security**, **JWT**, **MySQL** et **Angular**.

Ce projet permet la gestion des utilisateurs, des livres, des catégories et des emprunts avec une authentification sécurisée.

---

# Architecture

```
gestion-bibliotheque
│
├── bibliotheque-backend
│     ├── Spring Boot 3
│     ├── Spring Security
│     ├── JWT
│     ├── JPA / Hibernate
│     └── MySQL
│
├── bibliotheque-frontend
│     ├── Angular
│     ├── Angular Material
│     └── Bootstrap
│
└── bibliotheque_db.sql
```

---

# Technologies utilisées

## Backend

- Java 21
- Spring Boot 3
- Spring Security
- Spring Data JPA
- Hibernate
- JWT Authentication
- Maven
- Lombok
- MySQL

---

## Frontend

- Angular
- TypeScript
- Angular Material
- Bootstrap
- RxJS

---

# Fonctionnalités

## Authentification

✔ Connexion JWT

✔ Gestion des rôles

- ADMIN
- USER

✔ Sécurisation des API REST

---

## Gestion des catégories

- Ajouter une catégorie
- Modifier une catégorie
- Supprimer une catégorie
- Consulter toutes les catégories

---

## Gestion des livres

- Ajouter un livre
- Modifier un livre
- Supprimer un livre
- Consulter les livres
- Rechercher par auteur
- Consulter les livres disponibles

---

## Gestion des emprunts

- Emprunter un livre
- Retourner un livre
- Consulter ses emprunts
- Consulter tous les emprunts (ADMIN)

---

## Gestion des utilisateurs

- Authentification
- Attribution des rôles
- Consultation du profil

---

# Base de données

Le projet utilise MySQL.

Nom de la base :

```
bibliotheque_db
```

Le script SQL est fourni :

```
bibliotheque_db.sql
```
---

## 2. Importer la base MySQL

Créer une base :

```sql
CREATE DATABASE bibliotheque_db;
```

Importer ensuite :

```
bibliotheque_db.sql
```

---

## 3. Configurer application.properties

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bibliotheque_db

spring.datasource.username=root

spring.datasource.password=votre_password

spring.jpa.hibernate.ddl-auto=update

spring.jpa.show-sql=true
```

---

## 4. Lancer le Backend

Depuis le dossier :

```
bibliotheque-backend
```

Exécuter :

```bash
mvn spring-boot:run
```

ou

```bash
./mvnw spring-boot:run
```

Le serveur démarre sur :

```
http://localhost:8080
```

---

## 5. Lancer Angular

Depuis :

```
bibliotheque-frontend
```

Installer les dépendances :

```bash
npm install
```

Puis :

```bash
ng serve
```

Application disponible sur :

```
http://localhost:4200
```

---

# API REST

## Authentification

### Login

POST

```
/api/auth/login
```

---

## Livres

GET

```
/api/books
```

GET

```
/api/books/{id}
```

POST

```
/api/books
```

PUT

```
/api/books/{id}
```

DELETE

```
/api/books/{id}
```

GET

```
/api/books/available
```

GET

```
/api/books/search?author=
```

---

## Catégories

GET

```
/api/categories
```

GET

```
/api/categories/{id}
```

POST

```
/api/categories
```

PUT

```
/api/categories/{id}
```

DELETE

```
/api/categories/{id}
```

---

## Emprunts

GET

```
/api/loans
```

GET

```
/api/loans/mine
```

POST

```
/api/loans
```

PUT

```
/api/loans/{id}/return
```

---

# Sécurité

L'application utilise :

- JWT
- Spring Security
- Roles ADMIN / USER
- Bearer Token

Toutes les API sensibles nécessitent un JWT valide.

---

# Structure du Backend

```
src/main/java

com.suptechnology.bibliotheque

│
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
├── service
└── BibliothequeApplication
```

---

# Tests

Les API ont été testées avec :

- Postman

Tests réalisés :

✔ Login

✔ Création catégorie

✔ Modification catégorie

✔ Suppression catégorie

✔ Création livre

✔ Modification livre

✔ Recherche livre

✔ Emprunt

✔ Retour


# Auteur

**GOÏTA Cheick Salla**

SUPTECHNOLOGY

Projet académique

Développement Full Stack Java / Angular

2025-2026

