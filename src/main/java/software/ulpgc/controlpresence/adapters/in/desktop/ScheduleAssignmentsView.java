
package software.ulpgc.controlpresence.adapters.in.desktop;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import software.ulpgc.controlpresence.application.usecase.people.PeopleService;
import software.ulpgc.controlpresence.application.usecase.scheduling.ConsultScheduleAssignmentService;
import software.ulpgc.controlpresence.application.usecase.scheduling.ConsultScheduleService;
import software.ulpgc.controlpresence.application.usecase.scheduling.CreateScheduleAssignmentService;
import software.ulpgc.controlpresence.domain.model.Person;
import software.ulpgc.controlpresence.domain.model.Schedule;
import software.ulpgc.controlpresence.domain.model.ScheduleAssignment;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Provides the JavaFX view for managing schedule assignments.
 */
public class ScheduleAssignmentsView {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PeopleService peopleService;
    private final ConsultScheduleService consultScheduleService;
    private final CreateScheduleAssignmentService createAssignmentService;
    private final ConsultScheduleAssignmentService consultAssignmentService;

    private TableView<ScheduleAssignment> table;

    private ScheduleAssignmentsView(
            PeopleService peopleService,
            ConsultScheduleService consultScheduleService,
            CreateScheduleAssignmentService createAssignmentService,
            ConsultScheduleAssignmentService consultAssignmentService
    ) {
        this.peopleService = peopleService;
        this.consultScheduleService = consultScheduleService;
        this.createAssignmentService = createAssignmentService;
        this.consultAssignmentService = consultAssignmentService;
    }

    /**
     * Creates the schedule assignments page.
     *
     * @param peopleService the service used to retrieve people
     * @param consultScheduleService the service used to retrieve schedules
     * @param createAssignmentService the service used to create assignments
     * @param consultAssignmentService the service used to retrieve assignments
     * @return the configured page
     */
    public static VBox create(
            PeopleService peopleService,
            ConsultScheduleService consultScheduleService,
            CreateScheduleAssignmentService createAssignmentService,
            ConsultScheduleAssignmentService consultAssignmentService
    ) {
        return new ScheduleAssignmentsView(
                peopleService,
                consultScheduleService,
                createAssignmentService,
                consultAssignmentService
        ).createContent();
    }

    private VBox createContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        Label title = new Label("Schedule Assignments");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Assign working schedules to employees and manage their validity periods."
        );
        subtitle.getStyleClass().add("muted-text");

        table = createTable();

        Button assignButton = new Button("Assign Schedule");
        Button refreshButton = new Button("Refresh");

        assignButton.getStyleClass().add("schedule-add-button");
        refreshButton.getStyleClass().add("schedule-refresh-button");

        assignButton.setOnAction(event ->
                showAssignmentDialog().ifPresent(assignment -> {
                    try {
                        createAssignmentService.create(assignment);
                        refreshTable();
                        showInformation(
                                "Schedule assigned successfully."
                        );
                    } catch (RuntimeException exception) {
                        showError(exception.getMessage());
                    }
                })
        );

        refreshButton.setOnAction(event -> refreshTable());

        HBox toolbar = new HBox(10, assignButton, refreshButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(
                title,
                subtitle,
                toolbar,
                table
        );

        refreshTable();

        return content;
    }

    private TableView<ScheduleAssignment> createTable() {
        TableView<ScheduleAssignment> assignmentTable =
                new TableView<>();

        TableColumn<ScheduleAssignment, String> employeeColumn =
                new TableColumn<>("Employee");

        employeeColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().person().employeeNumber()
                )
        );

        TableColumn<ScheduleAssignment, String> nameColumn =
                new TableColumn<>("Full Name");

        nameColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().person().fullName()
                )
        );

        TableColumn<ScheduleAssignment, String> scheduleColumn =
                new TableColumn<>("Working Schedule");

        scheduleColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().schedule().name()
                )
        );

        TableColumn<ScheduleAssignment, String> startDateColumn =
                new TableColumn<>("Start Date");

        startDateColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        formatDate(data.getValue().startDate())
                )
        );

        TableColumn<ScheduleAssignment, String> endDateColumn =
                new TableColumn<>("End Date");

        endDateColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().endDate()
                                .map(this::formatDate)
                                .orElse("No end date")
                )
        );

        assignmentTable.getColumns().addAll(
                employeeColumn,
                nameColumn,
                scheduleColumn,
                startDateColumn,
                endDateColumn
        );

        assignmentTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        assignmentTable.setPlaceholder(
                new Label("No schedule assignments registered.")
        );

        return assignmentTable;
    }

    private Optional<ScheduleAssignment> showAssignmentDialog() {
        List<Person> people = peopleService.findAll();
        List<Schedule> schedules = consultScheduleService.findAll();

        if (people.isEmpty()) {
            showError("Register at least one person before assigning a schedule.");
            return Optional.empty();
        }

        if (schedules.isEmpty()) {
            showError("Create at least one working schedule before assigning it.");
            return Optional.empty();
        }

        Dialog<ScheduleAssignment> dialog = new Dialog<>();

        dialog.setTitle("Assign Working Schedule");
        dialog.setHeaderText(
                "Select an employee, a schedule and the assignment period."
        );

        ButtonType saveButton = new ButtonType(
                "Assign",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        ComboBox<Person> personComboBox =
                new ComboBox<>(
                        FXCollections.observableArrayList(people)
                );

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

        personComboBox.setPromptText("Select an employee");
        personComboBox.setMaxWidth(Double.MAX_VALUE);

        ComboBox<Schedule> scheduleComboBox =
                new ComboBox<>(
                        FXCollections.observableArrayList(schedules)
                );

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

        scheduleComboBox.setPromptText("Select a working schedule");
        scheduleComboBox.setMaxWidth(Double.MAX_VALUE);

        DatePicker startDatePicker = new DatePicker();
        startDatePicker.setPromptText("Start date");
        startDatePicker.setMaxWidth(Double.MAX_VALUE);

        DatePicker endDatePicker = new DatePicker();
        endDatePicker.setPromptText("Optional end date");
        endDatePicker.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(14);
        form.setPadding(new Insets(20));

        form.add(new Label("Employee:"), 0, 0);
        form.add(personComboBox, 1, 0);

        form.add(new Label("Working schedule:"), 0, 1);
        form.add(scheduleComboBox, 1, 1);

        form.add(new Label("Start date:"), 0, 2);
        form.add(startDatePicker, 1, 2);

        form.add(new Label("End date:"), 0, 3);
        form.add(endDatePicker, 1, 3);

        GridPane.setHgrow(personComboBox, Priority.ALWAYS);
        GridPane.setHgrow(scheduleComboBox, Priority.ALWAYS);
        GridPane.setHgrow(startDatePicker, Priority.ALWAYS);
        GridPane.setHgrow(endDatePicker, Priority.ALWAYS);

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
                            "Select an employee."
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

    private void refreshTable() {
        try {
            List<ScheduleAssignment> assignments =
                    new ArrayList<>();

            for (Person person : peopleService.findAll()) {
                assignments.addAll(
                        consultAssignmentService.findByPersonId(person.id())
                );
            }

            assignments.sort(
                    (first, second) ->
                            first.startDate().compareTo(second.startDate())
            );

            table.setItems(
                    FXCollections.observableArrayList(assignments)
            );

        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private String formatDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }

    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("ControlPresence");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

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
}
