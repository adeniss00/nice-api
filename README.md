# nice-api

API REST de gestion d'équipes et de joueurs de football, développée dans le cadre d'un exercice technique pour le club de l'OGC Nice (Ligue 1).

---

## Contexte

Le directeur sportif du club souhaite répertorier en base de données la liste de ses joueurs et le budget de l'équipe, afin de mieux gérer le marché des transferts.

---

## Stack technique

| Technologie | Version | Justification |
|---|---|---|
| Java | 21 | Version LTS stable, largement adoptée et maintenue jusqu'en 2029 |
| Spring Boot | 3.x | Évite de configurer manuellement chaque composant, le projet est opérationnel rapidement |
| Spring Data JPA / Hibernate | - | Pas besoin d'écrire du SQL pour les opérations courantes, les requêtes simples sont générées automatiquement |
| H2 (in-memory) | - | Aucune installation requise, la base démarre avec l'application — idéal pour tester sans setup |
| Lombok | - | Évite d'écrire les getters, setters et constructeurs à la main, le code reste lisible |
| Bean Validation | - | Les contraintes (`@NotBlank`, `@NotNull`...) sont déclarées directement sur le modèle, pas besoin de les vérifier manuellement dans le service |
| SpringDoc / Swagger UI | - | Génère automatiquement une interface pour tester l'API sans Postman |
| JUnit 5 + Mockito | - | JUnit pour structurer les tests, Mockito pour simuler les dépendances sans démarrer toute l'application |
| Maven | - | Gère les dépendances et le build, fichier `pom.xml` lisible et bien supporté par les IDE |

---

## Lancer le projet

### Prérequis

- Java 21
- Maven 3.8+

### Démarrage

```bash
mvn spring-boot:run
```

L'application démarre sur `http://localhost:8080`.

> ⚠️ La base de données H2 est **en mémoire** : les données sont perdues à chaque redémarrage. C'est un choix délibéré pour simplifier l'installation et les tests.

---

## Endpoints

### Équipes

| Méthode | URL | Description |
|---|---|---|
| `GET` | `/teams` | Liste paginée et triable des équipes |
| `POST` | `/teams` | Créer une équipe avec ou sans joueurs |

### Pagination et tri (`GET /teams`)

La pagination et le tri sont gérés côté serveur via Spring Data `Pageable`.

Exemples :

```
GET /teams?page=0&size=10
GET /teams?page=0&size=10&sort=name,asc
GET /teams?page=0&size=10&sort=acronym,desc
GET /teams?page=0&size=10&sort=budgetInitial,asc
```

Champs triables : `name`, `acronym`, `budgetInitial`.

---

## Règles métier

Lors de la création d'une équipe (`POST /teams`) :

- Le **nom** de l'équipe doit être unique.
- L'**acronyme** de l'équipe doit être unique.
- Le **coût total des joueurs** ne doit pas dépasser le `budgetInitial` de l'équipe.

En cas de violation, l'API retourne un `HTTP 400` avec le message d'erreur explicite.

---

## Exemples de requêtes

### Créer une équipe

```http
POST /teams
Content-Type: application/json
```

```json
{
  "teamName": "OGC Nice",
  "acronym": "OGCN",
  "budgetInitial": 10000000,
  "players": [
    {
      "name": "Kasper Schmeichel",
      "position": "GOALKEEPER",
      "numero": 1,
      "coutAcquisition": 500000
    },
    {
      "name": "Jean-Clair Todibo",
      "position": "DEFENDER",
      "numero": 4,
      "coutAcquisition": 2000000
    },
    {
      "name": "Khéphren Thuram",
      "position": "MIDFIELDER",
      "numero": 8,
      "coutAcquisition": 3000000
    },
    {
      "name": "Gaëtan Laborde",
      "position": "ATTACKER",
      "numero": 9,
      "coutAcquisition": 2500000
    }
  ]
}
```

Positions acceptées : `GOALKEEPER`, `DEFENDER`, `MIDFIELDER`, `ATTACKER`.

### Réponse (`201 Created`)

```json
{
  "id": 1,
  "teamName": "OGC Nice",
  "acronym": "OGCN",
  "budgetInitial": 10000000,
  "budgetUtilise": 8000000,
  "budgetRestant": 2000000,
  "players": [...]
}
```

---

## Documentation interactive (Swagger)

Accessible après démarrage :

```
http://localhost:8080/swagger-ui.html
```

La spec OpenAPI est disponible sur :

```
http://localhost:8080/v3/api-docs
```

---

## Javadoc

Générer la Javadoc :

```bash
mvn javadoc:javadoc
```

Ouvrir ensuite :

```
target/reports/apidocs/index.html
```

---

## Tests

```bash
mvn test
```

Le projet contient :

- **Tests unitaires** (`TeamServiceTest`) : vérifient la logique métier de façon isolée via Mockito.
- **Tests d'intégration** (`TeamControllerIntegrationTest`) : vérifient le comportement complet de l'API (HTTP → Service → Base de données).

---

## Accès à la console H2

En cours d'exécution, la base H2 est accessible via navigateur :

```
http://localhost:8080/h2-console
```

| Paramètre | Valeur |
|---|---|
| JDBC URL | `jdbc:h2:mem:testdb` |
| Username | `sa` |
| Password | `password` |

---

## Limitations connues

- La base H2 est en mémoire : aucune persistance entre les redémarrages (suffisant pour les tests, à remplacer par PostgreSQL en production).
- Pas d'endpoint `DELETE` ou `PUT` pour le moment (hors périmètre de l'exercice).
- En cas d'erreur métier, la réponse retourne le message sous forme de `String` brut (pas d'enveloppe JSON structurée).