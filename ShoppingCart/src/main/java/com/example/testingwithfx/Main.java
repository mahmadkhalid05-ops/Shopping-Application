package com.example.testingwithfx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {

        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("StartPage.fxml")));

        Scene scene = new Scene(root);

        primaryStage.setTitle("SHOPPING CART APPLICATION");
        primaryStage.setScene(scene);

        // Makes window fit screen correctly
        primaryStage.setMaximized(true);

        primaryStage.show();
    }

    public static void main(String[] args) {
        Admin admin = new Admin();
        admin.loadInventoryFromFiles();

        Customer customer = new Customer();

        launch(args);
    }
}