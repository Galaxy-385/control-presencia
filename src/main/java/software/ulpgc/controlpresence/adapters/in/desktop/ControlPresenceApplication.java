
package software.ulpgc.controlpresence.adapters.in.desktop;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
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
import javafx.util.StringConverter;
import javafx.application.Application;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlPersonRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlScheduleAssignmentRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlScheduleRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlOnCallDutyRepository;
import software.ulpgc.controlpresence.application.usecase.people.PeopleService;
import software.ulpgc.controlpresence.application.usecase.scheduling.ConsultScheduleAssignmentService;
import software.ulpgc.controlpresence.application.usecase.scheduling.ConsultScheduleService;
import software.ulpgc.controlpresence.application.usecase.scheduling.CreateScheduleAssignmentService;
import software.ulpgc.controlpresence.application.usecase.scheduling.CreateScheduleService;
import software.ulpgc.controlpresence.application.usecase.scheduling.CreateOnCallDutyService;
import software.ulpgc.controlpresence.application.usecase.scheduling.ConsultOnCallDutyService;
import software.ulpgc.controlpresence.domain.model.ContinuousSchedule;
import software.ulpgc.controlpresence.domain.model.Person;
import software.ulpgc.controlpresence.domain.model.Schedule;
import software.ulpgc.controlpresence.domain.model.ScheduleAssignment;
import software.ulpgc.controlpresence.domain.model.SplitSchedule;
import software.ulpgc.controlpresence.domain.model.TimeSlot;
import software.ulpgc.controlpresence.domain.model.OnCallDuty;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Main JavaFX application for ControlPresence.
 *
 * Provides the main window and navigation between application sections.
 */
public class ControlPresenceApplication extends Application {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private BorderPane root;
    private Button activeButton;

    private PeopleService peopleService;
    private ConsultScheduleService consultScheduleService;
    private CreateScheduleService createScheduleService;
    private CreateScheduleAssignmentService createScheduleAssignmentService;
    private ConsultScheduleAssignmentService consultScheduleAssignmentService;
    private CreateOnCallDutyService createOnCallDutyService;
    private ConsultOnCallDutyService consultOnCallDutyService;

    @Override
    public void start(Stage stage) {
        DatabaseConnection databaseConnection = new DatabaseConnection();

        PostgreSqlPersonRepository personRepository =
                new PostgreSqlPersonRepository(databaseConnection);

        PostgreSqlScheduleRepository scheduleRepository =
                new PostgreSqlScheduleRepository(databaseConnection);

        PostgreSqlScheduleAssignmentRepository assignmentRepository =
                new PostgreSqlScheduleAssignmentRepository(databaseConnection);

        PostgreSqlOnCallDutyRepository onCallDutyRepository =
                new PostgreSqlOnCallDutyRepository(databaseConnection);

        peopleService = new PeopleService(personRepository);

        consultScheduleService =
                new ConsultScheduleService(scheduleRepository);

        createScheduleService =
                new CreateScheduleService(scheduleRepository);

        createScheduleAssignmentService =
                new CreateScheduleAssignmentService(
                        personRepository,
                        scheduleRepository,
                        assignmentRepository
                );

        consultScheduleAssignmentService =
                new ConsultScheduleAssignmentService(assignmentRepository);

        createOnCallDutyService =
                new CreateOnCallDutyService(
                        personRepository,
                        onCallDutyRepository
                );

        consultOnCallDutyService =
                new ConsultOnCallDutyService(onCallDutyRepository);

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
        Button reportsButton = createMenuButton("▤   Reports", "Reports");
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
                reportsButton,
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
            case "Schedules" -> root.setCenter(createSchedulesTabsPage());
            case "Attendance" -> root.setCenter(
                    new AttendancePage(new DatabaseConnection())
            );
            case "Reports" -> root.setCenter(
                    new ReportsPage(new DatabaseConnection())
            );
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

        table.getColumns().addAll(employeeColumn, nameColumn);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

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
                new TextFormatter<String>(change ->
                        change.getControlNewText().matches("\\d*")
                                ? change
                                : null
                )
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

            String employeeNumber = employeeNumberField.getText().trim();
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
     * Creates the schedules section with its management tabs.
     *
     * @return the schedules section content
     */
    private VBox createSchedulesTabsPage() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Tab workingSchedulesTab = new Tab(
                "Working Schedules",
                createSchedulesPage()
        );

        Tab assignmentsTab = new Tab(
                "Schedule Assignments",
                createScheduleAssignmentsPage()
        );

        Tab onCallDutiesTab = new Tab(
                "On-call Duties",
                createOnCallDutiesPage()
        );

        workingSchedulesTab.setClosable(false);
        assignmentsTab.setClosable(false);
        onCallDutiesTab.setClosable(false);

        TabPane tabPane = new TabPane(
                workingSchedulesTab,
                assignmentsTab,
                onCallDutiesTab
        );

        VBox.setVgrow(tabPane, Priority.ALWAYS);
        content.getChildren().add(tabPane);

        return content;
    }

    /**
     * Creates the working schedules management page.
     *
     * @return the schedules page content
     */
    private VBox createSchedulesPage() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        Label title = new Label("Working Schedules");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Create and consult continuous and split working schedules."
        );
        subtitle.getStyleClass().add("muted-text");

        TableView<Schedule> table = new TableView<>();

        TableColumn<Schedule, String> nameColumn =
                new TableColumn<>("Schedule Name");

        nameColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().name()
                )
        );

        TableColumn<Schedule, String> typeColumn =
                new TableColumn<>("Schedule Type");

        typeColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        getScheduleType(data.getValue())
                )
        );

        TableColumn<Schedule, String> daysColumn =
                new TableColumn<>("Working Days");

        daysColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        getScheduleWorkingDays(data.getValue())
                )
        );

        TableColumn<Schedule, String> hoursColumn =
                new TableColumn<>("Working Hours");

        hoursColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        getScheduleHours(data.getValue())
                )
        );

        table.getColumns().addAll(
                nameColumn,
                typeColumn,
                daysColumn,
                hoursColumn
        );

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button addButton = new Button("Create Schedule");
        Button refreshButton = new Button("Refresh");

        addButton.getStyleClass().add("schedule-add-button");
        refreshButton.getStyleClass().add("schedule-refresh-button");

        addButton.setOnAction(event ->
                showScheduleDialog().ifPresent(schedule -> {
                    try {
                        createScheduleService.create(schedule);
                        refreshSchedules(table);
                        showInformation(
                                "Working schedule created successfully."
                        );
                    } catch (RuntimeException exception) {
                        showError(exception.getMessage());
                    }
                })
        );

        refreshButton.setOnAction(event -> refreshSchedules(table));

        HBox toolbar = new HBox(10, addButton, refreshButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(
                title,
                subtitle,
                toolbar,
                table
        );

        refreshSchedules(table);

        return content;
    }

    /**
     * Opens a dialog to create a continuous or split schedule.
     *
     * @return the resulting schedule
     */
    private Optional<Schedule> showScheduleDialog() {
        Dialog<Schedule> dialog = new Dialog<>();

        dialog.setTitle("Create Working Schedule");
        dialog.setHeaderText(
                "Enter the schedule information and working days."
        );

        ButtonType saveButton = new ButtonType(
                "Create",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        TextField nameField = new TextField();
        nameField.setPromptText("For example: Morning Schedule");

        ComboBox<String> typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Continuous", "Split");
        typeComboBox.setValue("Continuous");
        typeComboBox.setMaxWidth(Double.MAX_VALUE);

        TextField firstStartField = new TextField();
        TextField firstEndField = new TextField();
        TextField secondStartField = new TextField();
        TextField secondEndField = new TextField();

        firstStartField.setPromptText("08:00");
        firstEndField.setPromptText("16:00");
        secondStartField.setPromptText("16:00");
        secondEndField.setPromptText("20:00");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        form.add(new Label("Schedule name:"), 0, 0);
        form.add(nameField, 1, 0);

        form.add(new Label("Schedule type:"), 0, 1);
        form.add(typeComboBox, 1, 1);

        form.add(new Label("First interval:"), 0, 2);

        HBox firstInterval = new HBox(
                8,
                firstStartField,
                new Label("to"),
                firstEndField
        );

        form.add(firstInterval, 1, 2);

        Label secondIntervalLabel = new Label("Second interval:");

        HBox secondInterval = new HBox(
                8,
                secondStartField,
                new Label("to"),
                secondEndField
        );

        form.add(secondIntervalLabel, 0, 3);
        form.add(secondInterval, 1, 3);

        secondIntervalLabel.setVisible(false);
        secondIntervalLabel.setManaged(false);
        secondInterval.setVisible(false);
        secondInterval.setManaged(false);

        typeComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    boolean split = "Split".equals(newValue);

                    secondIntervalLabel.setVisible(split);
                    secondIntervalLabel.setManaged(split);
                    secondInterval.setVisible(split);
                    secondInterval.setManaged(split);
                }
        );

        Label daysLabel = new Label("Working days:");

        VBox daysContainer = new VBox(8);
        daysContainer.getStyleClass().add("schedule-days-container");

        HBox firstDaysRow = new HBox(12);
        HBox secondDaysRow = new HBox(12);

        List<CheckBox> dayCheckBoxes = new ArrayList<>();
        DayOfWeek[] days = DayOfWeek.values();

        for (int i = 0; i < days.length; i++) {
            DayOfWeek day = days[i];

            CheckBox checkBox = new CheckBox(
                    day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
            );

            dayCheckBoxes.add(checkBox);

            if (i < 4) {
                firstDaysRow.getChildren().add(checkBox);
            } else {
                secondDaysRow.getChildren().add(checkBox);
            }
        }

        daysContainer.getChildren().addAll(
                firstDaysRow,
                secondDaysRow
        );

        form.add(daysLabel, 0, 4);
        form.add(daysContainer, 1, 4);

        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(typeComboBox, Priority.ALWAYS);

        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(button -> {
            if (button != saveButton) {
                return null;
            }

            try {
                String name = nameField.getText().trim();

                if (name.isBlank()) {
                    throw new IllegalArgumentException(
                            "Schedule name is required."
                    );
                }

                Set<DayOfWeek> workingDays =
                        EnumSet.noneOf(DayOfWeek.class);

                for (int i = 0; i < days.length; i++) {
                    if (dayCheckBoxes.get(i).isSelected()) {
                        workingDays.add(days[i]);
                    }
                }

                if (workingDays.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Select at least one working day."
                    );
                }

                TimeSlot firstTimeSlot = new TimeSlot(
                        parseTime(firstStartField.getText()),
                        parseTime(firstEndField.getText())
                );

                UUID id = UUID.randomUUID();

                if ("Continuous".equals(typeComboBox.getValue())) {
                    return new ContinuousSchedule(
                            id,
                            name,
                            firstTimeSlot,
                            workingDays
                    );
                }

                TimeSlot secondTimeSlot = new TimeSlot(
                        parseTime(secondStartField.getText()),
                        parseTime(secondEndField.getText())
                );

                return new SplitSchedule(
                        id,
                        name,
                        List.of(firstTimeSlot, secondTimeSlot),
                        workingDays
                );

            } catch (DateTimeParseException exception) {
                showError(
                        "Invalid time. Enter the time using the HH:mm format."
                );
                return null;
            } catch (RuntimeException exception) {
                showError(exception.getMessage());
                return null;
            }
        });

        return dialog.showAndWait();
    }

    /**
     * Creates the schedule assignments management page.
     *
     * @return the assignments page content
     */
    private VBox createScheduleAssignmentsPage() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        Label title = new Label("Schedule Assignments");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Assign working schedules to people for specific periods."
        );
        subtitle.getStyleClass().add("muted-text");

        TableView<ScheduleAssignment> table = new TableView<>();

        TableColumn<ScheduleAssignment, String> employeeColumn =
                new TableColumn<>("Employee Number");

        employeeColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().person().employeeNumber()
                )
        );

        TableColumn<ScheduleAssignment, String> personColumn =
                new TableColumn<>("Full Name");

        personColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().person().fullName()
                )
        );

        TableColumn<ScheduleAssignment, String> scheduleColumn =
                new TableColumn<>("Working Schedule");

        scheduleColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().schedule().name()
                )
        );

        TableColumn<ScheduleAssignment, String> startDateColumn =
                new TableColumn<>("Start Date");

        startDateColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().startDate().toString()
                )
        );

        TableColumn<ScheduleAssignment, String> endDateColumn =
                new TableColumn<>("End Date");

        endDateColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().endDate()
                                .map(LocalDate::toString)
                                .orElse("Ongoing")
                )
        );

        table.getColumns().addAll(
                employeeColumn,
                personColumn,
                scheduleColumn,
                startDateColumn,
                endDateColumn
        );

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button assignButton = new Button("Assign Schedule");
        Button refreshButton = new Button("Refresh");

        assignButton.getStyleClass().add("schedule-add-button");
        refreshButton.getStyleClass().add("schedule-refresh-button");

        assignButton.setOnAction(event ->
                showScheduleAssignmentDialog().ifPresent(assignment -> {
                    try {
                        createScheduleAssignmentService.create(assignment);
                        refreshScheduleAssignments(table);
                        showInformation(
                                "Schedule assigned successfully."
                        );
                    } catch (RuntimeException exception) {
                        showError(exception.getMessage());
                    }
                })
        );

        refreshButton.setOnAction(
                event -> refreshScheduleAssignments(table)
        );

        HBox toolbar = new HBox(10, assignButton, refreshButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(
                title,
                subtitle,
                toolbar,
                table
        );

        refreshScheduleAssignments(table);

        return content;
    }

    /**
     * Opens a dialog to assign a schedule to a person.
     *
     * @return the resulting schedule assignment
     */
    private Optional<ScheduleAssignment> showScheduleAssignmentDialog() {
        Dialog<ScheduleAssignment> dialog = new Dialog<>();

        dialog.setTitle("Assign Working Schedule");
        dialog.setHeaderText(
                "Select a person, a schedule and the assignment period."
        );

        ButtonType saveButton = new ButtonType(
                "Assign",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        ComboBox<Person> personComboBox = new ComboBox<>();
        personComboBox.getItems().setAll(peopleService.findAll());
        personComboBox.setPromptText("Select a person");
        personComboBox.setMaxWidth(Double.MAX_VALUE);

        personComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Person person) {
                if (person == null) {
                    return "";
                }

                return person.employeeNumber() + " - " + person.fullName();
            }

            @Override
            public Person fromString(String value) {
                return null;
            }
        });

        ComboBox<Schedule> scheduleComboBox = new ComboBox<>();
        scheduleComboBox.getItems().setAll(
                consultScheduleService.findAll()
        );
        scheduleComboBox.setPromptText("Select a working schedule");
        scheduleComboBox.setMaxWidth(Double.MAX_VALUE);

        scheduleComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Schedule schedule) {
                return schedule == null ? "" : schedule.name();
            }

            @Override
            public Schedule fromString(String value) {
                return null;
            }
        });

        DatePicker startDatePicker = new DatePicker(LocalDate.now());
        DatePicker endDatePicker = new DatePicker();

        startDatePicker.setMaxWidth(Double.MAX_VALUE);
        endDatePicker.setMaxWidth(Double.MAX_VALUE);

        endDatePicker.setPromptText("No end date");

        Label informationLabel = new Label(
                "Leave the end date empty for an ongoing assignment."
        );
        informationLabel.getStyleClass().add("muted-text");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        form.add(new Label("Person:"), 0, 0);
        form.add(personComboBox, 1, 0);

        form.add(new Label("Working Schedule:"), 0, 1);
        form.add(scheduleComboBox, 1, 1);

        form.add(new Label("Start Date:"), 0, 2);
        form.add(startDatePicker, 1, 2);

        form.add(new Label("End Date:"), 0, 3);
        form.add(endDatePicker, 1, 3);

        form.add(informationLabel, 1, 4);

        GridPane.setHgrow(personComboBox, Priority.ALWAYS);
        GridPane.setHgrow(scheduleComboBox, Priority.ALWAYS);

        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(button -> {
            if (button != saveButton) {
                return null;
            }

            try {
                Person person = personComboBox.getValue();
                Schedule schedule = scheduleComboBox.getValue();
                LocalDate startDate = startDatePicker.getValue();
                LocalDate endDate = endDatePicker.getValue();

                if (person == null) {
                    throw new IllegalArgumentException(
                            "Select a person."
                    );
                }

                if (schedule == null) {
                    throw new IllegalArgumentException(
                            "Select a working schedule."
                    );
                }

                if (startDate == null) {
                    throw new IllegalArgumentException(
                            "Select a start date."
                    );
                }

                if (endDate != null && endDate.isBefore(startDate)) {
                    throw new IllegalArgumentException(
                            "End date cannot be before start date."
                    );
                }

                return new ScheduleAssignment(
                        UUID.randomUUID(),
                        person,
                        schedule,
                        startDate,
                        Optional.ofNullable(endDate)
                );

            } catch (RuntimeException exception) {
                showError(exception.getMessage());
                return null;
            }
        });

        return dialog.showAndWait();
    }

    /**
     * Creates the on-call duties management page.
     *
     * @return the on-call duties page content
     */
    private VBox createOnCallDutiesPage() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        Label title = new Label("On-call Duties");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Assign and consult on-call duties for registered people."
        );
        subtitle.getStyleClass().add("muted-text");

        TableView<OnCallDuty> table = new TableView<>();

        TableColumn<OnCallDuty, String> employeeColumn =
                new TableColumn<>("Employee Number");

        employeeColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().person().employeeNumber()
                )
        );

        TableColumn<OnCallDuty, String> personColumn =
                new TableColumn<>("Full Name");

        personColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().person().fullName()
                )
        );

        TableColumn<OnCallDuty, String> startColumn =
                new TableColumn<>("Start Date and Time");

        startColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().startDateTime()
                                .format(DATE_TIME_FORMATTER)
                )
        );

        TableColumn<OnCallDuty, String> endColumn =
                new TableColumn<>("End Date and Time");

        endColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().endDateTime()
                                .format(DATE_TIME_FORMATTER)
                )
        );

        table.getColumns().addAll(
                employeeColumn,
                personColumn,
                startColumn,
                endColumn
        );

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button addButton = new Button("Assign On-call Duty");
        Button refreshButton = new Button("Refresh");

        addButton.getStyleClass().add("schedule-add-button");
        refreshButton.getStyleClass().add("schedule-refresh-button");

        addButton.setOnAction(event ->
                showOnCallDutyDialog().ifPresent(duty -> {
                    try {
                        createOnCallDutyService.create(duty);
                        refreshOnCallDuties(table);

                        showInformation(
                                "On-call duty assigned successfully."
                        );
                    } catch (RuntimeException exception) {
                        showError(exception.getMessage());
                    }
                })
        );

        refreshButton.setOnAction(
                event -> refreshOnCallDuties(table)
        );

        HBox toolbar = new HBox(10, addButton, refreshButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(
                title,
                subtitle,
                toolbar,
                table
        );

        refreshOnCallDuties(table);

        return content;
    }

    /**
     * Opens a dialog to assign an on-call duty to a person.
     *
     * @return the resulting on-call duty
     */
    private Optional<OnCallDuty> showOnCallDutyDialog() {
        Dialog<OnCallDuty> dialog = new Dialog<>();

        dialog.setTitle("Assign On-call Duty");
        dialog.setHeaderText(
                "Select a person and define the on-call period."
        );

        ButtonType saveButton = new ButtonType(
                "Assign",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        ComboBox<Person> personComboBox = new ComboBox<>();
        personComboBox.getItems().setAll(peopleService.findAll());
        personComboBox.setPromptText("Select a person");
        personComboBox.setMaxWidth(Double.MAX_VALUE);

        personComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Person person) {
                if (person == null) {
                    return "";
                }

                return person.employeeNumber() + " - " + person.fullName();
            }

            @Override
            public Person fromString(String value) {
                return null;
            }
        });

        DatePicker startDatePicker = new DatePicker(LocalDate.now());
        DatePicker endDatePicker = new DatePicker(LocalDate.now());

        TextField startTimeField = new TextField("09:00");
        TextField endTimeField = new TextField("17:00");

        startTimeField.setPromptText("HH:mm");
        endTimeField.setPromptText("HH:mm");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        form.add(new Label("Person:"), 0, 0);
        form.add(personComboBox, 1, 0);

        form.add(new Label("Start Date:"), 0, 1);
        form.add(startDatePicker, 1, 1);

        form.add(new Label("Start Time:"), 0, 2);
        form.add(startTimeField, 1, 2);

        form.add(new Label("End Date:"), 0, 3);
        form.add(endDatePicker, 1, 3);

        form.add(new Label("End Time:"), 0, 4);
        form.add(endTimeField, 1, 4);

        GridPane.setHgrow(personComboBox, Priority.ALWAYS);

        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(button -> {
            if (button != saveButton) {
                return null;
            }

            try {
                Person person = personComboBox.getValue();

                if (person == null) {
                    throw new IllegalArgumentException(
                            "Select a person."
                    );
                }

                if (startDatePicker.getValue() == null
                        || endDatePicker.getValue() == null) {
                    throw new IllegalArgumentException(
                            "Both dates are required."
                    );
                }

                LocalDateTime startDateTime = LocalDateTime.of(
                        startDatePicker.getValue(),
                        parseTime(startTimeField.getText())
                );

                LocalDateTime endDateTime = LocalDateTime.of(
                        endDatePicker.getValue(),
                        parseTime(endTimeField.getText())
                );

                return new OnCallDuty(
                        UUID.randomUUID(),
                        person,
                        startDateTime,
                        endDateTime
                );

            } catch (DateTimeParseException exception) {
                showError(
                        "Invalid time. Use the HH:mm format."
                );
                return null;
            } catch (RuntimeException exception) {
                showError(exception.getMessage());
                return null;
            }
        });

        return dialog.showAndWait();
    }

    /**
     * Reloads the schedules table from the database.
     *
     * @param table the table to refresh
     */
    private void refreshSchedules(TableView<Schedule> table) {
        try {
            table.getItems().setAll(consultScheduleService.findAll());
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    /**
     * Reloads the schedule assignments for all registered people.
     *
     * @param table the table to refresh
     */
    private void refreshScheduleAssignments(
            TableView<ScheduleAssignment> table
    ) {
        try {
            List<ScheduleAssignment> assignments = new ArrayList<>();

            for (Person person : peopleService.findAll()) {
                assignments.addAll(
                        consultScheduleAssignmentService.findByPersonId(
                                person.id()
                        )
                );
            }

            assignments.sort(
                    (first, second) ->
                            first.startDate().compareTo(second.startDate())
            );

            table.getItems().setAll(assignments);

        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    /**
     * Reloads all on-call duties for registered people.
     *
     * @param table the table to refresh
     */
    private void refreshOnCallDuties(TableView<OnCallDuty> table) {
        try {
            List<OnCallDuty> duties = new ArrayList<>();

            for (Person person : peopleService.findAll()) {
                duties.addAll(
                        consultOnCallDutyService.findByPersonId(person.id())
                );
            }

            duties.sort(
                    (first, second) ->
                            first.startDateTime().compareTo(second.startDateTime())
            );

            table.getItems().setAll(duties);

        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    /**
     * Parses a time entered using the HH:mm format.
     *
     * @param value the time text
     * @return the parsed local time
     */
    private LocalTime parseTime(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "All time fields are required."
            );
        }

        return LocalTime.parse(value.trim(), TIME_FORMATTER);
    }

    /**
     * Returns the display name of a schedule type.
     *
     * @param schedule the schedule
     * @return the schedule type
     */
    private String getScheduleType(Schedule schedule) {
        if (schedule instanceof ContinuousSchedule) {
            return "Continuous";
        }

        if (schedule instanceof SplitSchedule) {
            return "Split";
        }

        return "Other";
    }

    /**
     * Returns the working days of a schedule in display format.
     *
     * @param schedule the schedule
     * @return the working days
     */
    private String getScheduleWorkingDays(Schedule schedule) {
        Set<DayOfWeek> workingDays;

        if (schedule instanceof ContinuousSchedule continuousSchedule) {
            workingDays = continuousSchedule.workingDays();
        } else if (schedule instanceof SplitSchedule splitSchedule) {
            workingDays = splitSchedule.workingDays();
        } else {
            return "Not available";
        }

        return workingDays.stream()
                .sorted()
                .map(day -> day.getDisplayName(
                        TextStyle.SHORT,
                        Locale.ENGLISH
                ))
                .collect(Collectors.joining(", "));
    }

    /**
     * Returns the working intervals of a schedule in display format.
     *
     * @param schedule the schedule
     * @return the working intervals
     */
    private String getScheduleHours(Schedule schedule) {
        if (schedule instanceof ContinuousSchedule continuousSchedule) {
            return formatTimeSlot(continuousSchedule.timeSlot());
        }

        if (schedule instanceof SplitSchedule splitSchedule) {
            return splitSchedule.timeSlots()
                    .stream()
                    .map(this::formatTimeSlot)
                    .collect(Collectors.joining(" / "));
        }

        return "Not available";
    }

    /**
     * Formats a time interval.
     *
     * @param timeSlot the interval to format
     * @return the formatted interval
     */
    private String formatTimeSlot(TimeSlot timeSlot) {
        return timeSlot.startTime().format(TIME_FORMATTER)
                + " - "
                + timeSlot.endTime().format(TIME_FORMATTER);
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
                "Working schedules and assignments"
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
