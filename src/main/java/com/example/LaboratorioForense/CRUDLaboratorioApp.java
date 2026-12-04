package com.example.LaboratorioForense;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class CRUDLaboratorioApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Login Laboratorio");
        //stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("icono.png"))));
        stage.setScene(scene);
        stage.show();
    }
}