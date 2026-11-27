package com.example.LaboratorioForense;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class LoginController {

    @FXML
    private TextField urlTxt;
    @FXML
    private TextField usuarioTxt;
    @FXML
    private PasswordField passwordTxt;

    @FXML
    public void initialize(){
        urlTxt.setOnAction(e -> usuarioTxt.requestFocus());
        usuarioTxt.setOnAction(event -> passwordTxt.requestFocus());
        passwordTxt.setOnAction(event -> ingresar());
        urlTxt.setText("jdbc:postgresql://localhost:5432/laboratorioforense");
    }

    @FXML
    private void ingresar(){

        //Estos valores se deben obtener de TextFields
        String url = urlTxt.getText();
        String usuario = usuarioTxt.getText();
        String password = passwordTxt.getText();


        //Validar que no esten vacios
        if(usuario.isEmpty()){
            mostrarAlerta("Ingrese un usuario.","Aviso", Alert.AlertType.WARNING);
            usuarioTxt.requestFocus();
            return;
        }
        if (password.isEmpty()){
            mostrarAlerta("Ingrese una contraseña.","Aviso", Alert.AlertType.WARNING);
            passwordTxt.requestFocus();
            return;
        }
        usuarioTxt.clear();
        passwordTxt.clear();

        //Probamos conexion
        Manejador db = new Manejador(url, usuario, password);

        if (!db.probarConexion()){
            mostrarAlerta("No se pudo establecer conexion a la base de datos.\n Verifica los datos y la red",
                    "Error de conexion",
                    Alert.AlertType.ERROR);
            usuarioTxt.requestFocus();
            return;
        }

        //Cargar CRUDEmpleados-view
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("CRUDEmpleados-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 600, 600);

            CRUDLaboratorioController controller = fxmlLoader.getController();
            controller.configurarConexion(url, usuario, password);

            Stage stage = (Stage) usuarioTxt.getScene().getWindow();
            stage.setTitle("Aplicacion CRUD Empleados JavaFX - by Burrola Campaña");
            stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("icono.png"))));
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        mostrarAlerta("Conexion exitosa.", "Conexion exitosa", Alert.AlertType.CONFIRMATION);

    }

    private void mostrarAlerta(String mensaje, String titulo, Alert.AlertType tipo){
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        //Obtener ventana principal
        Stage stage = null;
        if(usuarioTxt.getScene() != null)
            stage = (Stage) usuarioTxt.getScene().getWindow();
        if (stage != null){
            alerta.initOwner(stage); //Establecer componente padre
        }

        alerta.showAndWait();
    }
}
