module cl.duoc.gestor.reservahotel {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.gestor.reservahotel to javafx.fxml;
    exports cl.duoc.gestor.reservahotel;
}