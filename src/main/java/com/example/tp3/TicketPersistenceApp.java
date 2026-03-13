package com.example.tp3;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.Optional;

/**
 * Application JavaFX de gestion de tickets avec persistance SQLite.
 */
public class TicketPersistenceApp extends Application {

    private final TicketPersistenceService service;

    private TableView<SupportTicket> tableView;
    private TextField titleField;
    private TextArea descriptionArea;
    private ChoiceBox<SupportTicket.Status> statusChoice;
    private TextField searchField;
    private Button saveButton;
    private Button deleteButton;

    public TicketPersistenceApp() {
        DatabaseManager dbManager = new DatabaseManager();
        TicketDao dao = new SQLiteTicketDao(dbManager);
        this.service = new TicketPersistenceService(dao);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Gestionnaire de tickets");

        BorderPane root = new BorderPane();
        root.setTop(buildToolbar());
        root.setCenter(buildMainContent());
        root.setBottom(buildFooter());

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(getClass().getResource("/com/example/tp3/ticket-persistence.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.show();

        service.loadAll();
    }

    private ToolBar buildToolbar() {
        Button refresh = new Button("Rafraîchir");
        refresh.setOnAction(e -> service.loadAll());

        searchField = new TextField();
        searchField.setPromptText("Rechercher...");
        searchField.setOnAction(e -> service.search(searchField.getText()));
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) {
                service.loadAll();
            }
        });

        Button export = new Button("Exporter CSV");
        export.setOnAction(e -> doExport());

        ToolBar toolbar = new ToolBar(refresh, new Separator(), new Label("Rechercher :"), searchField, new Separator(), export);
        return toolbar;
    }

    private VBox buildMainContent() {
        tableView = new TableView<>();
        TableColumn<SupportTicket, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(80);

        TableColumn<SupportTicket, String> titleCol = new TableColumn<>("Titre");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(220);

        TableColumn<SupportTicket, SupportTicket.Status> statusCol = new TableColumn<>("Statut");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(140);

        TableColumn<SupportTicket, String> createdCol = new TableColumn<>("Créé le");
        createdCol.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getCreatedAt() == null ? "" : cellData.getValue().getCreatedAt().toString()));
        createdCol.setPrefWidth(180);

        tableView.getColumns().addAll(idCol, titleCol, statusCol, createdCol);
        tableView.setItems(service.getTickets());
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> onSelectionChanged(newSel));

        VBox tableContainer = new VBox(tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        GridPane form = buildForm();

        VBox content = new VBox(10, tableContainer, form);
        content.setPadding(new Insets(10));
        return content;
    }

    private GridPane buildForm() {
        titleField = new TextField();
        descriptionArea = new TextArea();
        descriptionArea.setPrefRowCount(4);
        statusChoice = new ChoiceBox<>();
        statusChoice.getItems().addAll(SupportTicket.Status.values());
        statusChoice.setValue(SupportTicket.Status.OPEN);

        saveButton = new Button("Ajouter");
        saveButton.setOnAction(e -> onSave());

        deleteButton = new Button("Supprimer");
        deleteButton.setOnAction(e -> onDelete());
        deleteButton.setDisable(true);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(new Label("Titre"), 0, 0);
        form.add(titleField, 1, 0);
        form.add(new Label("Description"), 0, 1);
        form.add(descriptionArea, 1, 1);
        form.add(new Label("Statut"), 0, 2);
        form.add(statusChoice, 1, 2);

        HBox buttons = new HBox(10, saveButton, deleteButton);
        form.add(buttons, 1, 3);

        return form;
    }

    private Label buildFooter() {
        Label footer = new Label("Gestionnaire de tickets - données stockées localement en SQLite.");
        footer.setPadding(new Insets(10));
        return footer;
    }

    private void onSelectionChanged(SupportTicket selected) {
        if (selected == null) {
            clearForm();
            deleteButton.setDisable(true);
            saveButton.setText("Ajouter");
            return;
        }
        titleField.setText(selected.getTitle());
        descriptionArea.setText(selected.getDescription());
        statusChoice.setValue(selected.getStatus());
        saveButton.setText("Mettre à jour");
        deleteButton.setDisable(false);
    }

    private void clearForm() {
        titleField.clear();
        descriptionArea.clear();
        statusChoice.setValue(SupportTicket.Status.OPEN);
        tableView.getSelectionModel().clearSelection();
    }

    private void onSave() {
        try {
            SupportTicket selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                SupportTicket newTicket = new SupportTicket();
                newTicket.setTitle(titleField.getText());
                newTicket.setDescription(descriptionArea.getText());
                newTicket.setStatus(statusChoice.getValue());
                service.create(newTicket);
            } else {
                selected.setTitle(titleField.getText());
                selected.setDescription(descriptionArea.getText());
                selected.setStatus(statusChoice.getValue());
                service.update(selected);
            }
            clearForm();
        } catch (Exception e) {
            showError("Erreur", "Impossible d'enregistrer le ticket", e);
        }
    }

    private void onDelete() {
        SupportTicket selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer la suppression");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer le ticket sélectionné ?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }
        if (!service.delete(selected)) {
            showError("Erreur", "Impossible de supprimer le ticket", null);
        }
        clearForm();
    }

    private void doExport() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exporter les tickets au format CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = chooser.showSaveDialog(tableView.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            TicketExporter exporter = new TicketExporter();
            exporter.exportCsv(service.getTickets(), file.toPath());
            Alert ok = new Alert(Alert.AlertType.INFORMATION);
            ok.setTitle("Export terminé");
            ok.setHeaderText(null);
            ok.setContentText("Export terminé : " + file.getAbsolutePath());
            ok.showAndWait();
        } catch (Exception e) {
            showError("Erreur d'export", "Impossible d'exporter le CSV", e);
        }
    }

    private void showError(String title, String message, Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        String text = message;
        if (ex != null && ex.getMessage() != null) {
            text += "\n" + ex.getMessage();
        }
        alert.setContentText(text);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
