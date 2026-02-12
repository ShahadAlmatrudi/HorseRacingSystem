module com.code.horseracingsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.code.horseracingsystem to javafx.fxml, javafx.base;
    exports com.code.horseracingsystem;
}
