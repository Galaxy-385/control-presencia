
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlAttendanceRecordRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlPersonRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlScheduleAssignmentRepository;
import software.ulpgc.controlpresence.application.usecase.attendance.ConsultDailyAttendanceSummaryService;
import software.ulpgc.controlpresence.application.usecase.attendance.RegisterAttendanceService;
import software.ulpgc.controlpresence.application.usecase.people.PeopleService;
import software.ulpgc.controlpresence.domain.model.AttendanceEventType;
import software.ulpgc.controlpresence.domain.model.AttendanceRecord;
import software.ulpgc.controlpresence.domain.model.DailyAttendanceSummary;
import software.ulpgc.controlpresence.domain.model.Person;
import software.ulpgc.controlpresence.domain.service.AttendanceEventValidator;
import software.ulpgc.controlpresence.domain.service.DailyAttendanceCalculator;
import software.ulpgc.controlpresence.domain.service.ScheduleAssignmentService;
import software.ulpgc.controlpresence.domain.service.ScheduleIntervalCalculator;
import software.ulpgc.controlpresence.ports.out.AttendanceRecordRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * JavaFX page for registering and consulting attendance information.
 */
public class AttendancePage extends VBox {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final PeopleService peopleService;
    private final RegisterAttendanceService registerAttendanceService;
    private final ConsultDailyAttendanceSummaryService dailySummaryService;
    private final AttendanceRecordRepository attendanceRecordRepository;

    private final ComboBox<Person> personComboBox = new ComboBox<>();
    private final DatePicker summaryDatePicker =
            new DatePicker(LocalDate.now());

    private final TableView<AttendanceRecord> attendanceTable =
            new TableView<>();

    private final Label scheduledTimeValue = new Label("-");
    private final Label workedTimeValue = new Label("-");
    private final Label latenessValue = new Label("-");
    private final Label earlyDepartureValue = new Label("-");
    private final Label attendanceStatusValue = new Label("No summary");
    private final Label pendingClockOutValue = new Label("-");

    /**
     * Creates the attendance page and initializes its dependencies.
     *
     * @param databaseConnection the database connection provider
     */
    public AttendancePage(DatabaseConnection databaseConnection) {
        PostgreSqlPersonRepository personRepository =
                new PostgreSqlPersonRepository(databaseConnection);

        PostgreSqlAttendanceRecordRepository attendanceRepository =
                new PostgreSqlAttendanceRecordRepository(databaseConnection);

        PostgreSqlScheduleAssignmentRepository assignmentRepository =
                new PostgreSqlScheduleAssignmentRepository(databaseConnection);

        this.peopleService = new PeopleService(personRepository);
        this.attendanceRecordRepository = attendanceRepository;

        ScheduleAssignmentService assignmentService =
                new ScheduleAssignmentService();

        this.registerAttendanceService = new RegisterAttendanceService(
                personRepository,
                attendanceRepository,
                assignmentRepository,
                new AttendanceEventValidator(),
                assignmentService
        );

        this.dailySummaryService = new ConsultDailyAttendanceSummaryService(
                personRepository,
                assignmentRepository,
                attendanceRepository,
                assignmentService,
                new ScheduleIntervalCalculator(),
                new DailyAttendanceCalculator()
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
                "Register attendance events and consult daily summaries."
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

        VBox summaryPanel = createDailySummaryPanel();

        VBox.setVgrow(attendanceTable, Priority.ALWAYS);

        getChildren().addAll(
                title,
                subtitle,
                toolbar,
                summaryPanel,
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
                (observable, oldValue, newValue) -> {
                    refreshAttendance();
                    clearDailySummary();
                }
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
     * Creates the daily attendance summary panel.
     *
     * @return the summary panel
     */
    private VBox createDailySummaryPanel() {
        Label sectionTitle = new Label("Daily Attendance Summary");
        sectionTitle.getStyleClass().add("attendance-summary-title");

        Label sectionDescription = new Label(
                "Select a date to calculate the employee's attendance."
        );
        sectionDescription.getStyleClass().add("muted-text");

        summaryDatePicker.setMaxWidth(180);

        Button consultButton = new Button("Consult Summary");
        consultButton.getStyleClass().add("attendance-summary-button");
        consultButton.setOnAction(event -> consultDailySummary());

        HBox dateToolbar = new HBox(
                10,
                summaryDatePicker,
                consultButton
        );
        dateToolbar.setAlignment(Pos.CENTER_LEFT);

        HBox metrics = new HBox(
                12,
                createMetricCard("Scheduled Time", scheduledTimeValue),
                createMetricCard("Worked Time", workedTimeValue),
                createMetricCard("Lateness", latenessValue),
                createMetricCard("Early Departure", earlyDepartureValue)
        );

        metrics.setAlignment(Pos.CENTER_LEFT);

        Label statusTitle = new Label("Attendance Status");
        statusTitle.getStyleClass().add("attendance-status-title");

        attendanceStatusValue.getStyleClass().add(
                "attendance-status-value"
        );

        Label pendingTitle = new Label("Pending Clock-out");
        pendingTitle.getStyleClass().add("attendance-status-title");

        pendingClockOutValue.getStyleClass().add(
                "attendance-status-value"
        );

        HBox statusRow = new HBox(
                30,
                new VBox(5, statusTitle, attendanceStatusValue),
                new VBox(5, pendingTitle, pendingClockOutValue)
        );

        VBox panel = new VBox(
                15,
                sectionTitle,
                sectionDescription,
                dateToolbar,
                metrics,
                statusRow
        );

        panel.getStyleClass().add("attendance-summary-panel");

        return panel;
    }

    /**
     * Creates an individual summary metric card.
     *
     * @param title the metric title
     * @param value the label displaying the metric value
     * @return the metric card
     */
    private VBox createMetricCard(String title, Label value) {
        Label cardTitle = new Label(title);
        cardTitle.getStyleClass().add("attendance-metric-title");

        value.getStyleClass().add("attendance-metric-value");

        VBox card = new VBox(8, cardTitle, value);
        card.getStyleClass().add("attendance-metric-card");
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    /**
     * Loads the registered people into the selector.
     */
    private void refreshPeople() {
        List<Person> people = peopleService.findAll();
        personComboBox.getItems().setAll(people);

        if (people.isEmpty()) {
            attendanceTable.getItems().clear();
            clearDailySummary();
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
            consultDailySummary();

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
     * Consults and displays the selected person's daily attendance summary.
     */
    private void consultDailySummary() {
        Person person = personComboBox.getValue();
        LocalDate date = summaryDatePicker.getValue();

        if (person == null) {
            showError("Select a person first.");
            return;
        }

        if (date == null) {
            showError("Select a date first.");
            return;
        }

        try {
            DailyAttendanceSummary summary =
                    dailySummaryService.consult(person.id(), date);

            displayDailySummary(summary);

        } catch (RuntimeException exception) {
            clearDailySummary();
            showError(exception.getMessage());
        }
    }

    /**
     * Displays the calculated daily attendance summary.
     *
     * @param summary the calculated summary
     */
    private void displayDailySummary(DailyAttendanceSummary summary) {
        scheduledTimeValue.setText(formatDuration(summary.scheduledTime()));
        workedTimeValue.setText(formatDuration(summary.workedTime()));
        latenessValue.setText(formatDuration(summary.lateness()));
        earlyDepartureValue.setText(
                formatDuration(summary.earlyDeparture())
        );

        attendanceStatusValue.setText(
                summary.absent() ? "Absent" : "Present"
        );

        pendingClockOutValue.setText(
                summary.pendingClockOut() ? "Yes" : "No"
        );
    }

    /**
     * Clears the displayed daily attendance summary.
     */
    private void clearDailySummary() {
        scheduledTimeValue.setText("-");
        workedTimeValue.setText("-");
        latenessValue.setText("-");
        earlyDepartureValue.setText("-");
        attendanceStatusValue.setText("No summary");
        pendingClockOutValue.setText("-");
    }

    /**
     * Formats a duration as hours and minutes.
     *
     * @param duration the duration to format
     * @return the formatted duration
     */
    private String formatDuration(Duration duration) {
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();

        return String.format("%02d:%02d", hours, minutes);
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
                message == null
                        ? "An unexpected error occurred."
                        : message
        );
        alert.showAndWait();
    }
}
