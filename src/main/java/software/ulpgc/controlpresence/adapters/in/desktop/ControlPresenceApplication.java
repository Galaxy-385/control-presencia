
package software.ulpgc.controlpresence.adapters.in.desktop;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Main JavaFX application for ControlPresence.
 */
public class ControlPresenceApplication extends Application {

    /**
     * Initializes and displays the main application window.
     *
     * @param stage the primary application stage
     */
    @Override
    public void start(Stage stage) {
        Label title = new Label("ControlPresence");

        StackPane root = new StackPane(title);
        Scene scene = new Scene(root, 1100, 700);

        stage.setTitle("ControlPresence");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }
}
