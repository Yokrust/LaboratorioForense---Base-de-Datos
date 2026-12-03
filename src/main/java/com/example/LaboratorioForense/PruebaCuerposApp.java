package com.example.LaboratorioForense;

import Controlador.CuerposController;
import DAO.Conexion;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import java.util.Optional;

public class PruebaCuerposApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Optional<String> password = pedirPassword();
        if (password.isEmpty()) {
            return;
        }

        FXMLLoader loader = new FXMLLoader(PruebaCuerposApp.class.getResource("cuerpos.fxml"));
        Scene scene = new Scene(loader.load());
        CuerposController controller = loader.getController();
        controller.setConexion(new Conexion(
                "jdbc:postgresql://localhost:5432/laboratorioforense", "postgres", password.get()));

        stage.setTitle("Prueba / Cuerpos");
        stage.setScene(scene);
        stage.show();
    }
    private Optional<String> pedirPassword() {
        Dialog<String> dialogo = new Dialog<>();
        dialogo.setTitle("Prueba / Cuerpos");
        dialogo.setHeaderText("Contraseña del usuario de postgres");
        PasswordField campo = new PasswordField();
        dialogo.getDialogPane().setContent(campo);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogo.setResultConverter(boton -> boton == ButtonType.OK ? campo.getText() : null);
        return dialogo.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}