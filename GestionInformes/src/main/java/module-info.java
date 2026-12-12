module com.clasedam.gestioninformes {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;//La conexion de la BBDD
    requires jasperreports;//Las clases de Jasper
    requires org.hsqldb;//La base de datos de HSQLDB
    requires javafx.swing;//El Swing Node que es el visor de JavaFX
    requires java.desktop;//Swing (el visor JRViewer es Swing)
    requires javafx.web;//El WebView de la ayuda

    opens com.clasedam.gestioninformes to javafx.fxml;
    exports com.clasedam.gestioninformes;
}
