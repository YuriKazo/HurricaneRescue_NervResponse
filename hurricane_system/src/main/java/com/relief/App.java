package com.relief;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.scene.Group;

import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static final double SCALE = .8;


    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(scaled(loadFXML("home")), 1600 * SCALE, 900 * SCALE);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setOnCloseRequest(event -> {
            com.model.ReliefApplication app = com.model.ReliefApplication.getInstance();
            if (app.viewAccount() != null) app.saveAccount(app.viewAccount().getID());
            app.logout();
        });
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(scaled(loadFXML(fxml)));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    private static Parent scaled(Parent root) {
        root.getTransforms().add(new Scale(SCALE, SCALE, 0, 0));
        return new Group(root);
    }

    public static void main(String[] args) {
        launch();
    }

}