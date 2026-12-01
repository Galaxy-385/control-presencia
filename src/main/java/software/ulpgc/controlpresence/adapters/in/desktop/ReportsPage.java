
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
import software.ulpgc.controlpresence.application.usecase.attendance.ConsultAttendancePeriodSummaryService;
import software.ulpgc.controlpresence.application.usecase.attendance.ConsultDailyAttendanceSummaryService;
import software.ulpgc.controlpresence.domain.model.AttendancePeriodSummary;
import software.ulpgc.controlpresence.domain.model.DailyAttendanceSummary;
import software.ulpgc.controlpresence.domain.model.Person;
import software.ulpgc.controlpresence.domain.service.DailyAttendanceCalculator;
import software.ulpgc.controlpresence.domain.service.ScheduleAssignmentService;
import software.ulpgc.controlpresence.domain.service.ScheduleIntervalCalculator;
import software.ulpgc.controlpresence.ports.in.attendance.ConsultDailyAttendanceSummaryUseCase;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * JavaFX page for consulting attendance reports over a date range.
 */
public class ReportsPage extends VBox {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ComboBox<Person> personComboBox = new ComboBox<>();

    private final DatePicker startDatePicker =
            new DatePicker(LocalDate.now().withDayOfMonth(1));

    private final DatePicker endDatePicker =
            new DatePicker(LocalDate.now());

    private final ConsultAttendancePeriodSummaryService periodSummaryService;

    private final TableView<DailyAttendanceSummary> reportTable =
            new TableView<>();

    private final Label scheduledTimeValue = new Label("-");
    private final Label workedTimeValue = new Label("-");
    private final Label latenessValue = new Label("-");
    private final Label earlyDepartureValue = new Label("-");
    private final Label absenceDaysValue = new Label("-");
    private final Label pendingDaysValue = new Label("-");

    /**
     * Creates the reports page and initializes its dependencies.
     *
     * @param databaseConnection the database connection provider
     */
    public ReportsPage(DatabaseConnection databaseConnection) {
        PostgreSqlPersonRepository personRepository =
                new PostgreSqlPersonRepository(databaseConnection);

        PostgreSqlScheduleAssignmentRepository assignmentRepository =
                new PostgreSqlScheduleAssignmentRepository(databaseConnection);

        PostgreSqlAttendanceRecordRepository attendanceRepository =
                new PostgreSqlAttendanceRecordRepository(databaseConnection);

        ScheduleAssignmentService assignmentService =
                new ScheduleAssignmentService();

        ConsultDailyAttendanceSummaryUseCase dailySummaryService =
                new ConsultDailyAttendanceSummaryService(
                        personRepository,
                        assignmentRepository,
                        attendanceRepository,
                        assignmentService,
                        new ScheduleIntervalCalculator(),
                        new DailyAttendanceCalculator()
                );

        this.periodSummaryService =
                new ConsultAttendancePeriodSummaryService(
                        personRepository,
                        assignmentRepository,
                        assignmentService,
                        dailySummaryService
                );

        initialize(personRepository.findAll());
    }

    /**
     * Builds the reports interface.
     *
     * @param people the registered people
     */
    private void initialize(List<Person> people) {
        setSpacing(20);
        setPadding(new Insets(30));

        Label title = new Label("Reports");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Consult attendance statistics and daily records over a selected period."
        );
        subtitle.getStyleClass().add("muted-text");

        configurePersonSelector(people);
        configureReportTable();

        VBox filtersPanel = createFiltersPanel();
        VBox summaryPanel = createSummaryPanel();

        VBox.setVgrow(reportTable, Priority.ALWAYS);

        getChildren().addAll(
                title,
                subtitle,
                filtersPanel,
                summaryPanel,
                reportTable
        );
    }

    /**
     * Configures the employee selector.
     *
     * @param people the registered people
     */
    private void configurePersonSelector(List<Person> people) {
        personComboBox.setPromptText("Select a person");
        personComboBox.setMaxWidth(Double.MAX_VALUE);
        personComboBox.getItems().setAll(people);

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
     * Creates the report filters panel.
     *
     * @return the configured filters panel
     */
    private VBox createFiltersPanel() {
        Label sectionTitle = new Label("Report Filters");
        sectionTitle.getStyleClass().add("attendance-summary-title");

        Label personLabel = new Label("Employee");
        Label startDateLabel = new Label("Start Date");
        Label endDateLabel = new Label("End Date");

        startDatePicker.setMaxWidth(Double.MAX_VALUE);
        endDatePicker.setMaxWidth(Double.MAX_VALUE);

        VBox personField = new VBox(7, personLabel, personComboBox);
        VBox startDateField = new VBox(7, startDateLabel, startDatePicker);
        VBox endDateField = new VBox(7, endDateLabel, endDatePicker);

        HBox filters = new HBox(
                15,
                personField,
                startDateField,
                endDateField
        );

        filters.setAlignment(Pos.BOTTOM_LEFT);

        HBox.setHgrow(personField, Priority.ALWAYS);
        HBox.setHgrow(startDateField, Priority.ALWAYS);
        HBox.setHgrow(endDateField, Priority.ALWAYS);

        Button consultButton = new Button("Generate Report");
        consultButton.getStyleClass().add("reports-generate-button");
        consultButton.setOnAction(event -> generateReport());

        VBox panel = new VBox(
                15,
                sectionTitle,
                filters,
                consultButton
        );

        panel.getStyleClass().add("attendance-summary-panel");

        return panel;
    }

    /**
     * Creates the period summary panel.
     *
     * @return the configured summary panel
     */
    private VBox createSummaryPanel() {
        Label sectionTitle = new Label("Period Summary");
        sectionTitle.getStyleClass().add("attendance-summary-title");

        HBox firstRow = new HBox(
                12,
                createMetricCard("Scheduled Time", scheduledTimeValue),
                createMetricCard("Worked Time", workedTimeValue),
                createMetricCard("Lateness", latenessValue)
        );

        HBox secondRow = new HBox(
                12,
                createMetricCard("Early Departure", earlyDepartureValue),
                createMetricCard("Absence Days", absenceDaysValue),
                createMetricCard("Pending Clock-outs", pendingDaysValue)
        );

        VBox panel = new VBox(
                15,
                sectionTitle,
                firstRow,
                secondRow
        );

        panel.getStyleClass().add("attendance-summary-panel");

        return panel;
    }

    /**
     * Creates an individual report metric card.
     *
     * @param title the metric title
     * @param value the label displaying the metric value
     * @return the configured metric card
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
     * Configures the daily report table.
     */
    private void configureReportTable() {
        TableColumn<DailyAttendanceSummary, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().date().format(DATE_FORMATTER)
                )
        );

        TableColumn<DailyAttendanceSummary, String> scheduledColumn =
                new TableColumn<>("Scheduled");

        scheduledColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        formatDuration(data.getValue().scheduledTime())
                )
        );

        TableColumn<DailyAttendanceSummary, String> workedColumn =
                new TableColumn<>("Worked");

        workedColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        formatDuration(data.getValue().workedTime())
                )
        );

        TableColumn<DailyAttendanceSummary, String> latenessColumn =
                new TableColumn<>("Lateness");

        latenessColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        formatDuration(data.getValue().lateness())
                )
        );

        TableColumn<DailyAttendanceSummary, String> earlyColumn =
                new TableColumn<>("Early Departure");

        earlyColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        formatDuration(data.getValue().earlyDeparture())
                )
        );

        TableColumn<DailyAttendanceSummary, String> absentColumn =
                new TableColumn<>("Absent");

        absentColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().absent() ? "Yes" : "No"
                )
        );

        TableColumn<DailyAttendanceSummary, String> pendingColumn =
                new TableColumn<>("Pending Clock-out");

        pendingColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().pendingClockOut() ? "Yes" : "No"
                )
        );

        reportTable.getColumns().addAll(
                dateColumn,
                scheduledColumn,
                workedColumn,
                latenessColumn,
                earlyColumn,
                absentColumn,
                pendingColumn
        );

        reportTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        reportTable.setPlaceholder(
                new Label("Generate a report to view daily attendance.")
        );
    }

    /**
     * Generates an attendance report for the selected employee and period.
     */
    private void generateReport() {
        Person person = personComboBox.getValue();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (person == null) {
            showError("Select an employee first.");
            return;
        }

        if (startDate == null || endDate == null) {
            showError("Select both start and end dates.");
            return;
        }

        if (endDate.isBefore(startDate)) {
            showError("End date cannot be before start date.");
            return;
        }

        try {
            AttendancePeriodSummary summary =
                    periodSummaryService.consult(
                            person.id(),
                            startDate,
                            endDate
                    );

            displaySummary(summary);

        } catch (RuntimeException exception) {
            clearSummary();
            showError(exception.getMessage());
        }
    }

    /**
     * Displays the calculated period summary and its daily details.
     *
     * @param summary the calculated attendance period summary
     */
    private void displaySummary(AttendancePeriodSummary summary) {
        scheduledTimeValue.setText(
                formatDuration(summary.scheduledTime())
        );

        workedTimeValue.setText(
                formatDuration(summary.workedTime())
        );

        latenessValue.setText(
                formatDuration(summary.lateness())
        );

        earlyDepartureValue.setText(
                formatDuration(summary.earlyDeparture())
        );

        absenceDaysValue.setText(
                String.valueOf(summary.absenceDays())
        );

        pendingDaysValue.setText(
                String.valueOf(summary.pendingClockOutDays())
        );

        reportTable.getItems().setAll(summary.dailySummaries());
    }

    /**
     * Clears the displayed report information.
     */
    private void clearSummary() {
        scheduledTimeValue.setText("-");
        workedTimeValue.setText("-");
        latenessValue.setText("-");
        earlyDepartureValue.setText("-");
        absenceDaysValue.setText("-");
        pendingDaysValue.setText("-");

        reportTable.getItems().clear();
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
     * Displays an error message.
     *
     * @param message the message to display
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Reports Error");
        alert.setHeaderText("The report could not be generated.");
        alert.setContentText(
                message == null
                        ? "An unexpected error occurred."
                        : message
        );
        alert.showAndWait();
    }
}
