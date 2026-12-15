module com.clasedam.gestioncine {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jasperreports;
    requires org.hsqldb;
    requires javafx.swing;
    requires java.desktop;
    requires javafx.web;

    opens com.clasedam.gestioncine to javafx.fxml;
    exports com.clasedam.gestioncine;
}
