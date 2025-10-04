package com.wiheto.browser;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        BrowserController controller = new BrowserController();
        root.setTop(controller.getToolbar());
        root.setCenter(controller.getWebView());

        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/application.css").toExternalForm());

        primaryStage.setTitle("Owexy浏览器");
        primaryStage.setScene(scene);
        primaryStage.show();

        controller.loadHome();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
