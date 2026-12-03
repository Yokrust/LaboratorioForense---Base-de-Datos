package Controlador;

import DAO.Conexion;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class PrincipalController {

    @FXML
    private Label lblUsuario;

    @FXML
    private CuerposController cuerposController;
    @FXML
    private CatalogosController catalogosController;
    @FXML
    private EquipoController equipoController;
    @FXML
    private PersonalController personalController;

    public void setConexion(Conexion conexion) {
        lblUsuario.setText("Usuario: " + conexion.getUser());

        if (cuerposController != null)
            cuerposController.setConexion(conexion);
        if(catalogosController != null)
            catalogosController.setConexion(conexion);
        if(equipoController != null)
            equipoController.setConexion(conexion);
        if(personalController != null)
            personalController.setConexion(conexion);
    }

    @FXML
    private void cerrarSesion() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    getClass().getResource("/com/example/LaboratorioForense/login-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Stage stage = (Stage) lblUsuario.getScene().getWindow();
            stage.setTitle("Login");
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
