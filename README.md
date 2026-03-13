# TP 03 - Persistance locale, CRUD et SQLite avec JavaFX

Ce projet implémente un gestionnaire de tickets JavaFX avec persistance locale SQLite.

## Structure principale
- `com.example.tp3.SupportTicket` : modèle métier
- `DatabaseManager` : gestion de la connexion SQLite + initialisation du schéma
- `TicketDao` / `SQLiteTicketDao` : DAO pour les opérations CRUD
- `TicketPersistenceService` : couche service exposant une `ObservableList` pour la vue
- `TicketPersistenceApp` : application JavaFX (TableView + formulaire)
- `TicketExporter` : export CSV

## Exécution

```sh
mvn javafx:run
```

## Tests

```sh
mvn test
```
