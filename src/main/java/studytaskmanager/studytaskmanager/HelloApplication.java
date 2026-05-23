package studytaskmanager.studytaskmanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import studytaskmanager.studytaskmanager.database.DatabaseInitializer;

import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        DatabaseInitializer.initialize();
        primaryStage = stage;
        showScene("login", "Study Task Manager - Login");
        stage.show();
    }

    public static void showScene(String fxmlName, String title) throws IOException {
        URL resource = HelloApplication.class.getResource("fxml/" + fxmlName + ".fxml");
        FXMLLoader loader = new FXMLLoader(resource);
        Scene scene = new Scene(loader.load(), 980, 640);
        primaryStage.setTitle(title);
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(560);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }
}
