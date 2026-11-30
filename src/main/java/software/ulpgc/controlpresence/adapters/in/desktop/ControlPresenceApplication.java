
package software.ulpgc.controlpresence.adapters.in.desktop;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Main JavaFX application for ControlPresence.
 *
 * Provides the main window and navigation between application sections.
 */
public class ControlPresenceApplication extends Application {

    private BorderPane root;
    private Button activeButton;

    @Override
    public void start(Stage stage) {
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
            case "People" -> root.setCenter(createPlaceholderPage(
                    "People",
                    "Manage the people registered in the system."
            ));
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
