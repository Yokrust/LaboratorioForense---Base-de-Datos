package Controlador;

import DAO.Conexion;
import Modelo.Procedimiento;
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
    @FXML
    private ProcedimientosController procedimientosController;
    @FXML
    private ProcedimientosRealizadosController procedimientosRealizadosController;
    @FXML
    private InformesController informesController;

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
        if(procedimientosController != null)
            procedimientosController.setConexion(conexion);
        if(procedimientosRealizadosController != null)
            procedimientosRealizadosController.setConexion(conexion);
        if(informesController != null)
            informesController.setConexion(conexion);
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
