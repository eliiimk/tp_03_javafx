# TP 03 - Persistance locale, CRUD et SQLite avec JavaFX

Ce projet est un **gestionnaire de tickets** JavaFX qui stocke ses données dans une base **SQLite locale**.
Il illustre une architecture **Vue (JavaFX) / Service / DAO** et un flux complet : saisie → validation → persistance → affichage.

---

## Structure du code

- **Modèle métier**
  - `com.example.tp3.SupportTicket` : objet métier représentant un ticket (id, titre, description, statut, date de création)

- **Connexion + initialisation SQLite**
  - `com.example.tp3.DatabaseManager` : création du fichier SQLite + création automatique de la table `ticket`

- **DAO (données)**
  - `com.example.tp3.TicketDao` : interface CRUD / recherche
  - `com.example.tp3.SQLiteTicketDao` : implémentation SQLite via JDBC

- **Service (métier + synchronisation JavaFX)**
  - `com.example.tp3.TicketPersistenceService` : expose une `ObservableList<SupportTicket>` pour la vue et garde les données synchronisées avec la base

- **UI JavaFX**
  - `com.example.tp3.TicketPersistenceApp` : interface avec un `TableView`, un formulaire de saisie, la recherche, la suppression et l'export CSV

- **Export CSV**
  - `com.example.tp3.TicketExporter` : export des données au format CSV (quoté et échappé)

- **Tests**
  - `src/test/java/com/example/tp3/TicketDaoTests.java`
  - `src/test/java/com/example/tp3/TicketPersistenceServiceTests.java`

---

## Exécution

1) Compiler :

```sh
mvn compile
```

2) Lancer l’application JavaFX :

```sh
mvn javafx:run
```

---

## Tests

```sh
mvn test
```

---

## Où sont stockées les données ?

La base SQLite est créée automatiquement dans :

- `~/.tp03-javafx/tickets.db`

C’est une base locale qui reste après fermeture de l’application.

---

## Fonctionnalités disponibles

- Création / modification / suppression de tickets
- Recherche en texte libre (titre + description)
- Refresh / rechargement depuis la base
- Export CSV (fichier choisi par l’utilisateur)

---

##  Notes rapides

- L’architecture **DAO + Service + UI** sépare clairement :
  - le SQL (DAO)
  - la logique métier (Service)
  - l’interface graphique (JavaFX)

- La `ObservableList` permet au `TableView` d’être mis à jour automatiquement lorsque les données changent.
