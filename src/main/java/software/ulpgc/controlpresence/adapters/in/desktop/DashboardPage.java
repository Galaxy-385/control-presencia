
package software.ulpgc.controlpresence.adapters.in.desktop;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.DatabaseConnection;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlAttendanceRecordRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlIncidentRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlPersonRepository;
import software.ulpgc.controlpresence.adapters.out.persistence.postgresql.repository.PostgreSqlScheduleRepository;
import software.ulpgc.controlpresence.domain.model.AttendanceEventType;
import software.ulpgc.controlpresence.domain.model.AttendanceRecord;
import software.ulpgc.controlpresence.domain.model.Incident;
import software.ulpgc.controlpresence.domain.model.Person;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Displays real-time application statistics and recent attendance activity.
 */
public class DashboardPage extends VBox {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm");

    private final PostgreSqlPersonRepository personRepository;
    private final PostgreSqlScheduleRepository scheduleRepository;
    private final PostgreSqlAttendanceRecordRepository attendanceRepository;
    private final PostgreSqlIncidentRepository incidentRepository;

    private final Label peopleValue = new Label("0");
    private final Label schedulesValue = new Label("0");
    private final Label clockInsValue = new Label("0");
    private final Label incidentsValue = new Label("0");

    private final Label statusLabel = new Label();

    private final TableView<AttendanceRecord> activityTable =
            new TableView<>();

    /**
     * Creates the dashboard using the application database.
     *
     * @param databaseConnection the database connection provider
     */
    public DashboardPage(DatabaseConnection databaseConnection) {
        this.personRepository =
                new PostgreSqlPersonRepository(databaseConnection);

        this.scheduleRepository =
                new PostgreSqlScheduleRepository(databaseConnection);

        this.attendanceRepository =
                new PostgreSqlAttendanceRecordRepository(databaseConnection);

        this.incidentRepository =
                new PostgreSqlIncidentRepository(databaseConnection);

        createInterface();
        refreshDashboard();
    }

    /**
     * Builds the dashboard interface.
     */
    private void createInterface() {
        setSpacing(20);
        setPadding(new Insets(30));

        Label title = new Label("Dashboard");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Overview of people, schedules and attendance activity."
        );
        subtitle.getStyleClass().add("muted-text");

        Label dateLabel = new Label(
                LocalDate.now().format(DATE_FORMATTER)
        );
        dateLabel.getStyleClass().add("muted-text");

        Button refreshButton = new Button("Refresh Dashboard");
        refreshButton.getStyleClass().add("people-refresh-button");
        refreshButton.setOnAction(event -> refreshDashboard());

        HBox header = new HBox(
                15,
                dateLabel,
                refreshButton
        );
        header.setAlignment(Pos.CENTER_LEFT);

        GridPane metricsGrid = new GridPane();
        metricsGrid.setHgap(15);
        metricsGrid.setVgap(15);

        metricsGrid.add(
                createMetricCard("REGISTERED PEOPLE", peopleValue),
                0,
                0
        );

        metricsGrid.add(
                createMetricCard("WORKING SCHEDULES", schedulesValue),
                1,
                0
        );

        metricsGrid.add(
                createMetricCard("TODAY'S CLOCK-INS", clockInsValue),
                0,
                1
        );

        metricsGrid.add(
                createMetricCard("TODAY'S INCIDENTS", incidentsValue),
                1,
                1
        );

        GridPane.setHgrow(metricsGrid.getChildren().get(0), Priority.ALWAYS);
        GridPane.setHgrow(metricsGrid.getChildren().get(1), Priority.ALWAYS);
        GridPane.setHgrow(metricsGrid.getChildren().get(2), Priority.ALWAYS);
        GridPane.setHgrow(metricsGrid.getChildren().get(3), Priority.ALWAYS);

        Label activityTitle = new Label("Recent Attendance Activity");
        activityTitle.getStyleClass().add("attendance-summary-title");

        configureActivityTable();

        statusLabel.getStyleClass().add("muted-text");

        VBox.setVgrow(activityTable, Priority.ALWAYS);

        getChildren().addAll(
                title,
                subtitle,
                header,
                metricsGrid,
                activityTitle,
                activityTable,
                statusLabel
        );
    }

    /**
     * Creates a dashboard metric card.
     *
     * @param title the metric title
     * @param value the label displaying the metric value
     * @return the configured metric card
     */
    private VBox createMetricCard(String title, Label value) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setMinHeight(110);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");

        value.getStyleClass().add("card-value");

        card.getChildren().addAll(titleLabel, value);

        return card;
    }

    /**
     * Configures the recent attendance activity table.
     */
    private void configureActivityTable() {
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

        TableColumn<AttendanceRecord, String> timeColumn =
                new TableColumn<>("Time");

        timeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().dateTime().format(TIME_FORMATTER)
                )
        );

        activityTable.getColumns().addAll(
                employeeColumn,
                nameColumn,
                eventColumn,
                timeColumn
        );

        activityTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        activityTable.setPlaceholder(
                new Label("No attendance activity recorded today.")
        );
    }

    /**
     * Reloads dashboard statistics and recent attendance activity.
     */
    private void refreshDashboard() {
        try {
            LocalDate today = LocalDate.now();

            List<Person> people = personRepository.findAll();

            int totalSchedules = scheduleRepository.findAll().size();

            Set<UUID> peopleWithClockIn = new HashSet<>();
            List<AttendanceRecord> todayRecords = new ArrayList<>();

            int todayIncidents = 0;

            for (Person person : people) {
                List<AttendanceRecord> personRecords =
                        attendanceRepository
                                .findByPersonIdOrderByDateTime(person.id());

                for (AttendanceRecord record : personRecords) {
                    if (record.dateTime().toLocalDate().equals(today)) {
                        todayRecords.add(record);

                        if (record.eventType() == AttendanceEventType.CLOCK_IN) {
                            peopleWithClockIn.add(person.id());
                        }
                    }
                }

                List<Incident> personIncidents =
                        incidentRepository
                                .findByPersonIdOrderByDate(person.id());

                todayIncidents += (int) personIncidents.stream()
                        .filter(incident -> incident.date().equals(today))
                        .count();
            }

            todayRecords.sort(
                    Comparator.comparing(AttendanceRecord::dateTime)
                            .reversed()
            );

            peopleValue.setText(String.valueOf(people.size()));
            schedulesValue.setText(String.valueOf(totalSchedules));
            clockInsValue.setText(
                    String.valueOf(peopleWithClockIn.size())
            );
            incidentsValue.setText(String.valueOf(todayIncidents));

            activityTable.getItems().setAll(
                    todayRecords.stream()
                            .limit(10)
                            .toList()
            );

            statusLabel.setText(
                    "Last updated: "
                            + java.time.LocalTime.now()
                            .format(TIME_FORMATTER)
            );

        } catch (RuntimeException exception) {
            statusLabel.setText(
                    "Could not load dashboard data: "
                            + (exception.getMessage() == null
                            ? "Unexpected error."
                            : exception.getMessage())
            );
        }
    }
}
