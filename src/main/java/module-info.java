module com.example.LaboratorioForense {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.dlsc.formsfx;
    requires java.desktop;
    requires java.sql;
    requires java.naming;
    requires org.postgresql.jdbc;

    opens com.example.LaboratorioForense to javafx.fxml;
    exports com.example.LaboratorioForense;
    exports Modelo;
    opens Modelo to javafx.fxml;
    exports Controlador;
    opens Controlador to javafx.fxml;
}