module com.example.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.example.demo to javafx.fxml, javafx.base;
    exports com.example.demo;
}
