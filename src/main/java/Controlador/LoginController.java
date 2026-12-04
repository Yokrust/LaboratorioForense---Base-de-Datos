package Controlador;

import DAO.Conexion;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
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
    private Label lblError;
    @FXML
    private Button btnSalir;

    @FXML
    public void initialize() {
        urlTxt.setOnAction(e -> usuarioTxt.requestFocus());
        usuarioTxt.setOnAction(event -> passwordTxt.requestFocus());
        passwordTxt.setOnAction(event -> ingresar());
        btnSalir.setOnAction(event -> Platform.exit());

        urlTxt.setText("jdbc:postgresql://localhost:5432/laboratorio_forense");
        usuarioTxt.setText("developer");
        passwordTxt.setText("psql123");
        ocultarError();
    }

    @FXML
    private void ingresar() {
        ocultarError();

        String url = urlTxt.getText().trim();
        String usuario = usuarioTxt.getText().trim();
        String password = passwordTxt.getText();

        if (url.isEmpty()) {
            mostrarError("Ingrese la URL de conexión.");
            urlTxt.requestFocus();
            return;
        }
        if (usuario.isEmpty()) {
            mostrarError("Ingrese un usuario.");
            usuarioTxt.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            mostrarError("Ingrese una contraseña.");
            passwordTxt.requestFocus();
            return;
        }

        Conexion conexion = new Conexion(url, usuario, password);

        if (!conexion.probarConexion()) {
            mostrarError("No se pudo conectar: verifica la URL, el usuario, la contraseña o que PostgreSQL esté activo.");
            passwordTxt.clear();
            passwordTxt.requestFocus();
            return;
        }

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    getClass().getResource("/com/example/LaboratorioForense/principal.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            PrincipalController controller = fxmlLoader.getController();
            controller.setConexion(conexion);

            Stage stage = (Stage) usuarioTxt.getScene().getWindow();
            stage.setTitle("Laboratorio Forense");
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana principal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void ocultarError() {
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}
