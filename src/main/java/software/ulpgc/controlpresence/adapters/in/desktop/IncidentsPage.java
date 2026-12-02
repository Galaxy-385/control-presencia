
package software.ulpgc.controlpresence.adapters.in.desktop;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlIncidentRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlPersonRepository;
import software.ulpgc.controlpresence.application.usecase.attendance.ConsultIncidentService;
import software.ulpgc.controlpresence.application.usecase.attendance.RegisterIncidentService;
import software.ulpgc.controlpresence.domain.model.Incident;
import software.ulpgc.controlpresence.domain.model.IncidentType;
import software.ulpgc.controlpresence.domain.model.Person;

import java.time.LocalDate;
import java.util.List;

/**
 * JavaFX page for registering and consulting attendance incidents.
 */
public class IncidentsPage extends VBox {

    private final ComboBox<Person> personComboBox = new ComboBox<>();
    private final DatePicker startDatePicker =
            new DatePicker(LocalDate.now().withDayOfMonth(1));
    private final DatePicker endDatePicker =
            new DatePicker(LocalDate.now());

    private final DatePicker incidentDatePicker =
            new DatePicker(LocalDate.now());

    private final ComboBox<IncidentType> incidentTypeComboBox =
            new ComboBox<>();

    private final TextArea descriptionArea = new TextArea();

    private final TableView<Incident> incidentTable =
            new TableView<>();

    private final RegisterIncidentService registerIncidentService;
    private final ConsultIncidentService consultIncidentService;

    /**
     * Creates the incidents page and initializes its services.
     *
     * @param databaseConnection the database connection provider
     */
    public IncidentsPage(DatabaseConnection databaseConnection) {
        PostgreSqlPersonRepository personRepository =
                new PostgreSqlPersonRepository(databaseConnection);

        PostgreSqlIncidentRepository incidentRepository =
                new PostgreSqlIncidentRepository(databaseConnection);

        registerIncidentService = new RegisterIncidentService(
                personRepository,
                incidentRepository
        );

        consultIncidentService = new ConsultIncidentService(
                personRepository,
                incidentRepository
        );

        initialize(personRepository.findAll());
    }

    /**
     * Builds the incidents interface.
     *
     * @param people the registered people
     */
    private void initialize(List<Person> people) {
        setSpacing(20);
        setPadding(new Insets(30));

        Label title = new Label("Incidents");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Register and consult attendance incidents."
        );
        subtitle.getStyleClass().add("muted-text");

        configurePersonSelector(people);
        configureIncidentTypeSelector();
        configureIncidentTable();

        VBox registrationPanel = createRegistrationPanel();
        VBox filtersPanel = createFiltersPanel();

        VBox.setVgrow(incidentTable, Priority.ALWAYS);

        getChildren().addAll(
                title,
                subtitle,
                registrationPanel,
                filtersPanel,
                incidentTable
        );
    }

    /**
     * Configures the employee selector.
     *
     * @param people the registered people
     */
    private void configurePersonSelector(List<Person> people) {
        personComboBox.getItems().setAll(people);
        personComboBox.setPromptText("Select an employee");
        personComboBox.setMaxWidth(Double.MAX_VALUE);

        personComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Person person) {
                if (person == null) {
                    return "";
                }

                return person.employeeNumber()
                        + " - "
                        + person.fullName();
            }

            @Override
            public Person fromString(String value) {
                return null;
            }
        });
    }

    /**
     * Configures the incident type selector.
     */
    private void configureIncidentTypeSelector() {
        incidentTypeComboBox.getItems().setAll(IncidentType.values());
        incidentTypeComboBox.setPromptText("Select incident type");
        incidentTypeComboBox.setMaxWidth(Double.MAX_VALUE);

        incidentTypeComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(IncidentType type) {
                if (type == null) {
                    return "";
                }

                return formatIncidentType(type);
            }

            @Override
            public IncidentType fromString(String value) {
                return null;
            }
        });
    }

    /**
     * Creates the incident registration panel.
     *
     * @return the configured registration panel
     */
    private VBox createRegistrationPanel() {
        Label sectionTitle = new Label("Register Incident");
        sectionTitle.getStyleClass().add("attendance-summary-title");

        Label employeeLabel = new Label("Employee");
        Label dateLabel = new Label("Incident Date");
        Label typeLabel = new Label("Incident Type");
        Label descriptionLabel = new Label("Description");

        incidentDatePicker.setMaxWidth(Double.MAX_VALUE);
        descriptionArea.setPromptText(
                "Describe the incident..."
        );
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefRowCount(3);

        VBox employeeField = new VBox(7, employeeLabel, personComboBox);
        VBox dateField = new VBox(7, dateLabel, incidentDatePicker);
        VBox typeField = new VBox(7, typeLabel, incidentTypeComboBox);

        HBox firstRow = new HBox(
                15,
                employeeField,
                dateField,
                typeField
        );

        HBox.setHgrow(employeeField, Priority.ALWAYS);
        HBox.setHgrow(dateField, Priority.ALWAYS);
        HBox.setHgrow(typeField, Priority.ALWAYS);

        VBox descriptionField = new VBox(
                7,
                descriptionLabel,
                descriptionArea
        );

        Button registerButton = new Button("Register Incident");
        registerButton.getStyleClass().add("incident-register-button");
        registerButton.setOnAction(event -> registerIncident());

        VBox panel = new VBox(
                15,
                sectionTitle,
                firstRow,
                descriptionField,
                registerButton
        );

        panel.getStyleClass().add("attendance-summary-panel");

        return panel;
    }

    /**
     * Creates the incident consultation filters panel.
     *
     * @return the configured filters panel
     */
    private VBox createFiltersPanel() {
        Label sectionTitle = new Label("Incident History");
        sectionTitle.getStyleClass().add("attendance-summary-title");

        Label startLabel = new Label("Start Date");
        Label endLabel = new Label("End Date");

        startDatePicker.setMaxWidth(Double.MAX_VALUE);
        endDatePicker.setMaxWidth(Double.MAX_VALUE);

        VBox startField = new VBox(7, startLabel, startDatePicker);
        VBox endField = new VBox(7, endLabel, endDatePicker);

        HBox filters = new HBox(15, startField, endField);
        filters.setAlignment(Pos.BOTTOM_LEFT);

        HBox.setHgrow(startField, Priority.ALWAYS);
        HBox.setHgrow(endField, Priority.ALWAYS);

        Button consultButton = new Button("Consult Incidents");
        consultButton.getStyleClass().add("incident-consult-button");
        consultButton.setOnAction(event -> consultIncidents());

        Button refreshButton = new Button("Refresh People");
        refreshButton.getStyleClass().add("incident-refresh-button");
        refreshButton.setOnAction(event -> refreshPeople());

        HBox actions = new HBox(
                10,
                consultButton,
                refreshButton
        );

        VBox panel = new VBox(
                15,
                sectionTitle,
                filters,
                actions
        );

        panel.getStyleClass().add("attendance-summary-panel");

        return panel;
    }

    /**
     * Configures the incidents table.
     */
    private void configureIncidentTable() {
        TableColumn<Incident, String> employeeColumn =
                new TableColumn<>("Employee Number");

        employeeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().person().employeeNumber()
                )
        );

        TableColumn<Incident, String> nameColumn =
                new TableColumn<>("Employee");

        nameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().person().fullName()
                )
        );

        TableColumn<Incident, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().date().toString()
                )
        );

        TableColumn<Incident, String> typeColumn =
                new TableColumn<>("Incident Type");

        typeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        formatIncidentType(data.getValue().type())
                )
        );

        TableColumn<Incident, String> descriptionColumn =
                new TableColumn<>("Description");

        descriptionColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().description()
                )
        );

        incidentTable.getColumns().addAll(
                employeeColumn,
                nameColumn,
                dateColumn,
                typeColumn,
                descriptionColumn
        );

        incidentTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        incidentTable.setPlaceholder(
                new Label("No incidents to display.")
        );
    }

    /**
     * Registers an incident using the selected information.
     */
    private void registerIncident() {
        Person person = personComboBox.getValue();
        LocalDate date = incidentDatePicker.getValue();
        IncidentType type = incidentTypeComboBox.getValue();
        String description = descriptionArea.getText().trim();

        if (person == null) {
            showError("Select an employee.");
            return;
        }

        if (date == null) {
            showError("Select the incident date.");
            return;
        }

        if (type == null) {
            showError("Select an incident type.");
            return;
        }

        if (description.isBlank()) {
            showError("Enter an incident description.");
            return;
        }

        try {
            registerIncidentService.register(
                    person.id(),
                    date,
                    type,
                    description
            );

            descriptionArea.clear();
            incidentTypeComboBox.getSelectionModel().clearSelection();

            showInformation("Incident registered successfully.");

            consultIncidents();

        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    /**
     * Consults incidents for the selected employee and date range.
     */
    private void consultIncidents() {
        Person person = personComboBox.getValue();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (person == null) {
            showError("Select an employee to consult incidents.");
            return;
        }

        if (startDate == null || endDate == null) {
            showError("Select both dates.");
            return;
        }

        if (endDate.isBefore(startDate)) {
            showError("End date cannot be before start date.");
            return;
        }

        try {
            List<Incident> incidents = consultIncidentService.consult(
                    person.id(),
                    startDate,
                    endDate
            );

            incidentTable.getItems().setAll(incidents);

        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    /**
     * Reloads the employee selector.
     */
    private void refreshPeople() {
        try {
            Person selected = personComboBox.getValue();

            PostgreSqlPersonRepository personRepository =
                    new PostgreSqlPersonRepository(
                            new DatabaseConnection()
                    );

            List<Person> people = personRepository.findAll();

            personComboBox.getItems().setAll(people);

            if (selected != null) {
                people.stream()
                        .filter(person -> person.id().equals(selected.id()))
                        .findFirst()
                        .ifPresent(personComboBox::setValue);
            }

        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    /**
     * Converts an incident type into a readable label.
     *
     * @param type the incident type
     * @return the formatted incident type
     */
    private String formatIncidentType(IncidentType type) {
        return switch (type) {
            case ABSENCE -> "Absence";
            case LATENESS -> "Lateness";
            case EARLY_DEPARTURE -> "Early Departure";
            case OTHER -> "Other";
        };
    }

    /**
     * Displays an information message.
     *
     * @param message the message to display
     */
    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Incidents");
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
        alert.setTitle("Incidents Error");
        alert.setHeaderText("The operation could not be completed.");
        alert.setContentText(
                message == null
                        ? "An unexpected error occurred."
                        : message
        );
        alert.showAndWait();
    }
}
