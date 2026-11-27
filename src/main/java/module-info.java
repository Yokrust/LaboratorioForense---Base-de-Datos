module com.example.LaboratorioForense {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.dlsc.formsfx;
    requires java.desktop;
    requires java.sql;
    requires java.naming;

    opens com.example.LaboratorioForense to javafx.fxml;
    exports com.example.LaboratorioForense;
}