
package software.ulpgc.controlpresence.adapters.in.desktop;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlPersonRepository;
import software.ulpgc.controlpresence.application.usecase.people.PeopleService;
import software.ulpgc.controlpresence.domain.model.Person;

import java.util.Optional;
import java.util.UUID;

/**
 * Main JavaFX application for ControlPresence.
 *
 * Provides the main window and navigation between application sections.
 */
public class ControlPresenceApplication extends Application {

    private BorderPane root;
    private Button activeButton;
    private PeopleService peopleService;

    @Override
    public void start(Stage stage) {
        peopleService = new PeopleService(
                new PostgreSqlPersonRepository(new DatabaseConnection())
        );

        root = new BorderPane();

        root.setLeft(createSidebar());
        root.setCenter(createDashboard());

        Scene scene = new Scene(root, 1100, 700);

        var stylesheet = getClass().getResource("/styles.css");

        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        } else {
            throw new IllegalStateException(
                    "Stylesheet not found: /styles.css"
            );
        }

        stage.setTitle("ControlPresence");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Creates the sidebar containing the application navigation.
     *
     * @return the configured sidebar
     */
    private VBox createSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(230);

        Label brand = new Label("ControlPresence");
        brand.getStyleClass().add("brand");

        Label subtitle = new Label("ATTENDANCE MANAGEMENT");
        subtitle.getStyleClass().add("sidebar-subtitle");

        Label navigationTitle = new Label("NAVIGATION");
        navigationTitle.getStyleClass().add("sidebar-subtitle");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button homeButton = createMenuButton("⌂   Dashboard", "Dashboard");
        Button peopleButton = createMenuButton("♙   People", "People");
        Button schedulesButton = createMenuButton("▦   Schedules", "Schedules");
        Button attendanceButton = createMenuButton("✓   Attendance", "Attendance");
        Button incidentsButton = createMenuButton("!   Incidents", "Incidents");

        sidebar.getChildren().addAll(
                brand,
                subtitle,
                spacer,
                navigationTitle,
                homeButton,
                peopleButton,
                schedulesButton,
                attendanceButton,
                incidentsButton
        );

        Label footer = new Label("ControlPresence © 2026");
        footer.getStyleClass().add("sidebar-subtitle");

        sidebar.getChildren().add(footer);

        return sidebar;
    }

    /**
     * Creates a navigation button and connects it to its corresponding page.
     *
     * @param text the button text
     * @param page the destination page
     * @return the configured navigation button
     */
    private Button createMenuButton(String text, String page) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);

        if ("Dashboard".equals(page)) {
            setActiveButton(button);
        }

        button.setOnAction(event -> {
            setActiveButton(button);
            showPage(page);
        });

        return button;
    }

    /**
     * Updates the visual state of the selected navigation button.
     *
     * @param button the selected button
     */
    private void setActiveButton(Button button) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("active");
        }

        activeButton = button;

        if (!activeButton.getStyleClass().contains("active")) {
            activeButton.getStyleClass().add("active");
        }
    }

    /**
     * Displays the selected application section.
     *
     * @param page the section to display
     */
    private void showPage(String page) {
        switch (page) {
            case "Dashboard" -> root.setCenter(createDashboard());
            case "People" -> root.setCenter(createPeoplePage());
            case "Schedules" -> root.setCenter(createPlaceholderPage(
                    "Schedules",
                    "Manage working schedules and shifts."
            ));
            case "Attendance" -> root.setCenter(createPlaceholderPage(
                    "Attendance",
                    "View and manage attendance records."
            ));
            case "Incidents" -> root.setCenter(createPlaceholderPage(
                    "Incidents",
                    "View and manage registered incidents."
            ));
            default -> root.setCenter(createDashboard());
        }
    }

    /**
     * Creates the people management page.
     *
     * @return the people page content
     */
    private VBox createPeoplePage() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        Label title = new Label("People");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Register, consult, update and delete people."
        );
        subtitle.getStyleClass().add("muted-text");

        TableView<Person> table = new TableView<>();

        TableColumn<Person, String> employeeColumn =
                new TableColumn<>("Employee Number");

        employeeColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().employeeNumber()
                )
        );

        TableColumn<Person, String> nameColumn =
                new TableColumn<>("Full Name");

        nameColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().fullName()
                )
        );

        employeeColumn.setPrefWidth(250);
        nameColumn.setPrefWidth(450);

        table.getColumns().addAll(employeeColumn, nameColumn);
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        ObservableList<Person> people =
                FXCollections.observableArrayList();

        table.setItems(people);

        Button addButton = new Button("Add Person");
        Button editButton = new Button("Edit Person");
        Button deleteButton = new Button("Delete Person");
        Button refreshButton = new Button("Refresh");

        addButton.getStyleClass().add("people-add-button");
        editButton.getStyleClass().add("people-edit-button");
        deleteButton.getStyleClass().add("people-delete-button");
        refreshButton.getStyleClass().add("people-refresh-button");

        addButton.setOnAction(event ->
                showPersonDialog(null).ifPresent(person -> {
                    try {
                        peopleService.save(person);
                        refreshPeople(table);
                        showInformation("Person saved successfully.");
                    } catch (RuntimeException exception) {
                        showError(exception.getMessage());
                    }
                })
        );

        editButton.setOnAction(event -> {
            Person selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showError("Select a person to edit.");
                return;
            }

            showPersonDialog(selected).ifPresent(person -> {
                try {
                    peopleService.save(person);
                    refreshPeople(table);
                    showInformation("Person updated successfully.");
                } catch (RuntimeException exception) {
                    showError(exception.getMessage());
                }
            });
        });

        deleteButton.setOnAction(event -> {
            Person selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showError("Select a person to delete.");
                return;
            }

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Delete Person");
            confirmation.setHeaderText(
                    "Delete " + selected.fullName() + "?"
            );
            confirmation.setContentText(
                    "Are you sure you want to delete this person?"
            );

            confirmation.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        boolean deleted =
                                peopleService.deleteById(selected.id());

                        if (deleted) {
                            refreshPeople(table);
                            showInformation("Person deleted successfully.");
                        } else {
                            showError(
                                    "The selected person no longer exists."
                            );
                        }
                    } catch (RuntimeException exception) {
                        showError(exception.getMessage());
                    }
                }
            });
        });

        refreshButton.setOnAction(event -> refreshPeople(table));

        HBox toolbar = new HBox(
                10,
                addButton,
                editButton,
                deleteButton,
                refreshButton
        );
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(
                title,
                subtitle,
                toolbar,
                table
        );

        refreshPeople(table);

        return content;
    }

    /**
     * Opens a dialog to create or edit a person.
     *
     * @param person the person to edit, or null when creating a new person
     * @return the resulting person
     */
    private Optional<Person> showPersonDialog(Person person) {
        Dialog<Person> dialog = new Dialog<>();

        dialog.setTitle(person == null ? "Add Person" : "Edit Person");
        dialog.setHeaderText(
                person == null
                        ? "Enter the new person's information."
                        : "Update the person's information."
        );

        ButtonType saveButton = new ButtonType(
                "Save",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField employeeNumberField = new TextField();
        TextField fullNameField = new TextField();

        employeeNumberField.setPromptText("Employee number");
        fullNameField.setPromptText("Full name");

        employeeNumberField.setTextFormatter(
                new TextFormatter<String>(change -> {
                    String newText = change.getControlNewText();

                    if (newText.matches("\\d*")) {
                        return change;
                    }

                    return null;
                })
        );

        if (person != null) {
            employeeNumberField.setText(person.employeeNumber());
            fullNameField.setText(person.fullName());
        }

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        form.add(new Label("Employee Number:"), 0, 0);
        form.add(employeeNumberField, 1, 0);
        form.add(new Label("Full Name:"), 0, 1);
        form.add(fullNameField, 1, 1);

        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(button -> {
            if (button != saveButton) {
                return null;
            }

            String employeeNumber =
                    employeeNumberField.getText().trim();

            String fullName = fullNameField.getText().trim();

            if (employeeNumber.isBlank() || fullName.isBlank()) {
                showError("Both fields are required.");
                return null;
            }

            UUID id = person == null
                    ? UUID.randomUUID()
                    : person.id();

            return new Person(id, employeeNumber, fullName);
        });

        return dialog.showAndWait();
    }

    /**
     * Reloads the people table from the database.
     *
     * @param table the table to refresh
     */
    private void refreshPeople(TableView<Person> table) {
        try {
            table.getItems().setAll(peopleService.findAll());
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    /**
     * Displays an information message.
     *
     * @param message the message to display
     */
    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("ControlPresence");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Displays an error message.
     *
     * @param message the message to display
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("Operation could not be completed.");
        alert.setContentText(
                message == null
                        ? "An unexpected error occurred."
                        : message
        );
        alert.showAndWait();
    }

    /**
     * Creates the main dashboard.
     *
     * @return the dashboard content
     */
    private VBox createDashboard() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        Label title = new Label("Dashboard");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Welcome to the ControlPresence attendance management system."
        );
        subtitle.getStyleClass().add("muted-text");

        VBox welcomeCard = new VBox(10);
        welcomeCard.getStyleClass().add("card");

        Label welcomeTitle = new Label("Welcome to ControlPresence");
        welcomeTitle.getStyleClass().add("card-value");

        Label description = new Label(
                "Manage people, schedules, attendance and incidents " +
                        "from one centralized application."
        );
        description.getStyleClass().add("muted-text");

        welcomeCard.getChildren().addAll(
                welcomeTitle,
                description
        );

        Label summaryTitle = new Label("Application Modules");
        summaryTitle.getStyleClass().add("page-title");

        VBox peopleCard = createInfoCard(
                "PEOPLE",
                "People management"
        );

        VBox schedulesCard = createInfoCard(
                "SCHEDULES",
                "Working schedule management"
        );

        VBox attendanceCard = createInfoCard(
                "ATTENDANCE",
                "Attendance records"
        );

        VBox incidentsCard = createInfoCard(
                "INCIDENTS",
                "Incident management"
        );

        content.getChildren().addAll(
                title,
                subtitle,
                welcomeCard,
                summaryTitle,
                peopleCard,
                schedulesCard,
                attendanceCard,
                incidentsCard
        );

        return content;
    }

    /**
     * Creates an informational card for a dashboard section.
     *
     * @param title the card title
     * @param description the card description
     * @return the configured card
     */
    private VBox createInfoCard(String title, String description) {
        VBox card = new VBox(8);
        card.getStyleClass().add("card");

        Label cardTitle = new Label(title);
        cardTitle.getStyleClass().add("card-title");

        Label cardDescription = new Label(description);
        cardDescription.getStyleClass().add("muted-text");

        card.getChildren().addAll(
                cardTitle,
                cardDescription
        );

        return card;
    }

    /**
     * Creates a temporary page for sections that are not implemented yet.
     *
     * @param title the page title
     * @param description the page description
     * @return the page content
     */
    private VBox createPlaceholderPage(String title, String description) {
        VBox content = new VBox(15);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.TOP_LEFT);

        Label pageTitle = new Label(title);
        pageTitle.getStyleClass().add("page-title");

        Label pageDescription = new Label(description);
        pageDescription.getStyleClass().add("muted-text");

        VBox informationCard = new VBox(10);
        informationCard.getStyleClass().add("card");

        Label message = new Label("Section under development");
        message.getStyleClass().add("card-value");

        Label explanation = new Label(
                "This section will be implemented in the next " +
                        "development stages of ControlPresence."
        );
        explanation.getStyleClass().add("muted-text");

        informationCard.getChildren().addAll(
                message,
                explanation
        );

        content.getChildren().addAll(
                pageTitle,
                pageDescription,
                informationCard
        );

        return content;
    }
}
