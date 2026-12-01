
package software.ulpgc.controlpresence.adapters.in.desktop;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlAttendanceRecordRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlPersonRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlScheduleAssignmentRepository;
import software.ulpgc.controlpresence.application.usecase.attendance.RegisterAttendanceService;
import software.ulpgc.controlpresence.application.usecase.people.PeopleService;
import software.ulpgc.controlpresence.domain.model.AttendanceEventType;
import software.ulpgc.controlpresence.domain.model.AttendanceRecord;
import software.ulpgc.controlpresence.domain.model.Person;
import software.ulpgc.controlpresence.domain.service.AttendanceEventValidator;
import software.ulpgc.controlpresence.domain.service.ScheduleAssignmentService;
import software.ulpgc.controlpresence.ports.out.AttendanceRecordRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * JavaFX page for registering and consulting attendance events.
 */
public class AttendancePage extends VBox {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final PeopleService peopleService;
    private final RegisterAttendanceService registerAttendanceService;
    private final AttendanceRecordRepository attendanceRecordRepository;

    private final ComboBox<Person> personComboBox = new ComboBox<>();
    private final TableView<AttendanceRecord> attendanceTable =
            new TableView<>();

    /**
     * Creates the attendance page and initializes its dependencies.
     *
     * @param databaseConnection the database connection provider
     */
    public AttendancePage(DatabaseConnection databaseConnection) {
        this.peopleService = new PeopleService(
                new PostgreSqlPersonRepository(databaseConnection)
        );

        this.attendanceRecordRepository =
                new PostgreSqlAttendanceRecordRepository(databaseConnection);

        this.registerAttendanceService = new RegisterAttendanceService(
                new PostgreSqlPersonRepository(databaseConnection),
                new PostgreSqlAttendanceRecordRepository(databaseConnection),
                new PostgreSqlScheduleAssignmentRepository(databaseConnection),
                new AttendanceEventValidator(),
                new ScheduleAssignmentService()
        );

        initialize();
    }

    /**
     * Builds the attendance interface.
     */
    private void initialize() {
        setSpacing(20);
        setPadding(new Insets(30));

        Label title = new Label("Attendance");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Register clock-in and clock-out events and consult attendance records."
        );
        subtitle.getStyleClass().add("muted-text");

        configurePersonSelector();
        configureAttendanceTable();

        Button clockInButton = new Button("Clock In");
        clockInButton.getStyleClass().add("attendance-clock-in-button");

        Button clockOutButton = new Button("Clock Out");
        clockOutButton.getStyleClass().add("attendance-clock-out-button");

        Button refreshButton = new Button("Refresh");
        refreshButton.getStyleClass().add("schedule-refresh-button");

        clockInButton.setOnAction(event ->
                registerEvent(AttendanceEventType.CLOCK_IN)
        );

        clockOutButton.setOnAction(event ->
                registerEvent(AttendanceEventType.CLOCK_OUT)
        );

        refreshButton.setOnAction(event -> refreshAttendance());

        HBox toolbar = new HBox(
                10,
                personComboBox,
                clockInButton,
                clockOutButton,
                refreshButton
        );
        toolbar.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(personComboBox, Priority.ALWAYS);

        VBox.setVgrow(attendanceTable, Priority.ALWAYS);

        getChildren().addAll(
                title,
                subtitle,
                toolbar,
                attendanceTable
        );

        refreshPeople();
    }

    /**
     * Configures the employee selector.
     */
    private void configurePersonSelector() {
        personComboBox.setPromptText("Select a person");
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

        personComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        refreshAttendance()
        );
    }

    /**
     * Configures the attendance records table.
     */
    private void configureAttendanceTable() {
        TableColumn<AttendanceRecord, String> employeeColumn =
                new TableColumn<>("Employee Number");

        employeeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().person().employeeNumber()
                )
        );

        TableColumn<AttendanceRecord, String> nameColumn =
                new TableColumn<>("Full Name");

        nameColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().person().fullName()
                )
        );

        TableColumn<AttendanceRecord, String> eventColumn =
                new TableColumn<>("Event");

        eventColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().eventType() == AttendanceEventType.CLOCK_IN
                                ? "Clock In"
                                : "Clock Out"
                )
        );

        TableColumn<AttendanceRecord, String> dateTimeColumn =
                new TableColumn<>("Date and Time");

        dateTimeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().dateTime()
                                .format(DATE_TIME_FORMATTER)
                )
        );

        TableColumn<AttendanceRecord, String> originColumn =
                new TableColumn<>("Origin");

        originColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().origin())
        );

        attendanceTable.getColumns().addAll(
                employeeColumn,
                nameColumn,
                eventColumn,
                dateTimeColumn,
                originColumn
        );

        attendanceTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
    }

    /**
     * Loads the registered people into the selector.
     */
    private void refreshPeople() {
        List<Person> people = peopleService.findAll();
        personComboBox.getItems().setAll(people);

        if (people.isEmpty()) {
            attendanceTable.getItems().clear();
        }
    }

    /**
     * Registers a clock-in or clock-out event for the selected person.
     *
     * @param eventType the attendance event type
     */
    private void registerEvent(AttendanceEventType eventType) {
        Person person = personComboBox.getValue();

        if (person == null) {
            showError("Select a person first.");
            return;
        }

        try {
            registerAttendanceService.register(
                    person.id(),
                    eventType,
                    LocalDateTime.now(),
                    "DESKTOP"
            );

            refreshAttendance();

            showInformation(
                    eventType == AttendanceEventType.CLOCK_IN
                            ? "Clock-in registered successfully."
                            : "Clock-out registered successfully."
            );

        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    /**
     * Refreshes the attendance records of the selected person.
     */
    private void refreshAttendance() {
        Person person = personComboBox.getValue();

        if (person == null) {
            attendanceTable.getItems().clear();
            return;
        }

        attendanceTable.getItems().setAll(
                attendanceRecordRepository
                        .findByPersonIdOrderByDateTime(person.id())
        );
    }

    /**
     * Displays an information message.
     *
     * @param message the message to display
     */
    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Attendance");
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
        alert.setTitle("Attendance Error");
        alert.setHeaderText("The operation could not be completed.");
        alert.setContentText(
                message == null ? "An unexpected error occurred." : message
        );
        alert.showAndWait();
    }
}
