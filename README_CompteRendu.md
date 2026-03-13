# Compte-rendu du TP 03 - Persistance locale, CRUD et SQLite avec JavaFX

## 1) Architecture choisie

L’application est organisée en couches distinctes pour séparer les responsabilités :

- **UI (JavaFX)** : responsable de l’affichage et des interactions utilisateur (TableView, formulaires, boutons). Elle ne contient pas de logique métier ni de SQL.
- **Service** : `TicketPersistenceService` gère la logique métier (validation, synchronisation d’une `ObservableList`, orchestration CRUD) et expose la liste observable à la vue.
- **DAO (Data Access Object)** : `TicketDao` + `SQLiteTicketDao` isolent totalement l’accès à la base de données (requêtes SQL, conversion objet/row). La vue et le service ne connaissent pas les détails de la base.
- **Base SQLite** : gérée par `DatabaseManager`, qui crée le fichier local et initialise le schéma si nécessaire.

Cette architecture permet de garder le code maintenable, testable et réutilisable, en particulier si l’on souhaite changer de mécanisme de persistance (fichier JSON, base distante, etc.).

## 2) Rôle du DAO

Le DAO est l’abstraction qui se charge de :

- transformer les objets métiers (`SupportTicket`) en lignes de base de données (INSERT/UPDATE/DELETE/SELECT)
- exécuter les requêtes SQL et gérer les exceptions JDBC
- renvoyer des objets métier propres et immuables à la couche supérieure

Le DAO évite que le reste de l’application contienne du SQL. Cela simplifie les tests (on peut mocker `TicketDao`) et facilite l’évolution (changement de base ou de schéma).

## 3) Fonctionnement global du CRUD

### Création
1. L’utilisateur saisit les champs dans le formulaire.
2. La vue crée un `SupportTicket` et appelle `service.create()`.
3. Le service valide le ticket puis appelle `dao.insert()`.
4. Le DAO exécute un `INSERT` SQL et retourne l’objet enrichi de l’`id` généré.
5. Le service ajoute le ticket retourné à l’`ObservableList` pour rafraîchir la TableView.

### Lecture
1. Au démarrage, la vue appelle `service.loadAll()`.
2. Le service charge la liste via `dao.findAll()` et fait `tickets.setAll(...)`.
3. La TableView observe l’`ObservableList` et s’actualise automatiquement.

### Mise à jour
1. L’utilisateur sélectionne un ticket depuis la TableView (sélection = objet métier).
2. Le formulaire est pré-rempli. Après modification, le service est appelé (`service.update(...)`).
3. Le service valide et appelle `dao.update()` qui exécute l’`UPDATE` SQL.
4. La service remplace le ticket dans l’`ObservableList` (mise à jour visible immédiatement).

### Suppression
1. L’utilisateur clique sur Supprimer.
2. Confirmation puis appel `service.delete(ticket)`.
3. Le service appelle `dao.delete(id)` et retire l’item de l’`ObservableList`.

## 4) Difficultés rencontrées

- **Synchronisation UI / base** : il est important de conserver une source de vérité (la base). Sans cela, on risque d’avoir des divergences entre la TableView et la base après refresh ou modifications.
- **Gestion du format de date** : SQLite n’a pas de type `datetime` natif. La solution retenue est d’enregistrer les dates au format ISO (texte) et de les retransformer en `LocalDateTime` en lecture.
- **Limitation de l’objet métier** : `SupportTicket` est un POJO et ne possède pas de `Property` JavaFX, ce qui oblige à gérer le rafraîchissement manuellement pour certaines colonnes (notamment la date). Une version plus riche avec `StringProperty`, `ObjectProperty` serait plus fluide.

## 5) Améliorations possibles

- **Séparer la vue en FXML + contrôleur** (version bonus) pour une interface plus modulaire et testable.
- **Ajout de validation plus riche** (taille max, champs obligatoires, messages dans l’UI).
- **Historique / journalisation** des modifications (audit trail).
- **Pagination / tri** pour le `TableView` quand les données deviennent volumineuses.
- **Gestion des erreurs plus fine** (afficher le détail technique dans un log, faire des traductions d’erreur SQL en message utilisateur).
- **Tests UI automatisés** (TestFX) pour valider l’interface.
